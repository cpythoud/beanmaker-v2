package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbAccess;

import org.beanmaker.v2.runtime.DbBeanLanguage;

import org.beanmaker.v2.util.Strings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implements the language operations that the application needs on its languages table: finding a language from
 * its tag, the default language, the bare language, and the working language of a user from the locales of an HTTP
 * request. Created with {@link #builder()}.
 * <p>
 * The table and field names default to {@code languages}, {@code iso}, {@code region} and
 * {@code default_language}; a language without region has a NULL region.
 */
public class LanguageHelper {
    private final String table;
    private final String isoField;
    private final String regionField;
    private final String defaultLanguageField;
    private final Class<? extends DbBeanLanguage> languageClass;
    private final DbAccess dbAccess;

    private LanguageHelper(
            String table,
            String isoField,
            String regionField,
            String defaultLanguageField,
            Class<? extends DbBeanLanguage> languageClass,
            DbAccess dbAccess)
    {
        this.table = table;
        this.isoField = isoField;
        this.regionField = regionField;
        this.defaultLanguageField = defaultLanguageField;
        this.languageClass = languageClass;
        this.dbAccess = dbAccess;
    }

    /**
     * {@return a new builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * {@return the name of the languages table}
     */
    public String getTable() {
        return table;
    }

    /**
     * {@return the name of the ISO code field}
     */
    public String getIsoField() {
        return isoField;
    }

    /**
     * {@return the name of the region code field}
     */
    public String getRegionField() {
        return regionField;
    }

    /**
     * {@return the name of the default language field}
     */
    public String getDefaultLanguageField() {
        return defaultLanguageField;
    }

    /**
     * {@return the class of the languages}
     */
    public Class<? extends DbBeanLanguage> getLanguageClass() {
        return languageClass;
    }

    /**
     * {@return the database access}
     */
    public DbAccess getDbAccess() {
        return dbAccess;
    }

    /**
     * The parts of a language tag.
     * @param iso the ISO code.
     * @param region the region code, or null for none.
     */
    public record IsoRegionPair(String iso, String region) { }

    /**
     * Splits a language tag, such as {@code fr} or {@code fr-CH}.
     * @param tag the tag.
     * @return the ISO code and the region code.
     * @throws IllegalArgumentException if the tag has more than two parts.
     */
    public static IsoRegionPair getIsoRegionPair(String tag) {
        String[] parts = tag.split("-");
        if (parts.length == 1)
            return new IsoRegionPair(parts[0], null);
        if (parts.length == 2)
            return new IsoRegionPair(parts[0], parts[1]);

        throw new IllegalArgumentException("Invalid ISO tag: " + tag);
    }

    /**
     * Creates a language tag.
     * @param iso the ISO code.
     * @param region the region code, can be null or empty.
     * @return the tag, {@code iso} or {@code iso-region}.
     */
    public static String getTag(String iso, String region) {
        if (Strings.isEmpty(region))
            return iso;
        return iso + "-" + region;
    }

    /**
     * Creates a language tag from the language and the country of a locale.
     * @param locale the locale.
     * @return the tag.
     */
    public static String getTag(Locale locale) {
        return getTag(locale.getLanguage(), locale.getCountry());
    }

    /**
     * Finds a language from its tag. A tag without region only matches a language without region.
     * @param tag the tag, such as {@code fr} or {@code fr-CH}.
     * @param <B> the type of the language.
     * @return the language, or an empty Optional if there is none.
     * @throws IllegalArgumentException if the tag has more than two parts.
     */
    public <B extends DbBeanLanguage> Optional<B> fromTag(String tag) {
        var isoRegionPair = getIsoRegionPair(tag);
        if (isoRegionPair.region() == null)
            return SingleElements.getBean(
                    getLanguageTagQuery(isoRegionPair),
                    stat -> stat.setString(1, isoRegionPair.iso()),
                    languageClass,
                    dbAccess
            );

        return SingleElements.getBean(
                getLanguageTagQuery(isoRegionPair),
                stat -> {
                    stat.setString(1, isoRegionPair.iso());
                    stat.setString(2, isoRegionPair.region());
                },
                languageClass,
                dbAccess
        );
    }

    String getLanguageTagQuery(IsoRegionPair isoRegionPair) {
        if (isoRegionPair.region() == null)
            return "SELECT id FROM %s WHERE %s=? AND %s IS NULL".formatted(table, isoField, regionField);

        return "SELECT id FROM %s WHERE %s=? AND %s=?".formatted(table, isoField, regionField);
    }

    /**
     * Returns the default language.
     * @param <B> the type of the language.
     * @return the default language.
     * @throws java.util.NoSuchElementException if no language is marked as the default language.
     * @throws IllegalStateException if several languages are marked as the default language.
     */
    public <B extends DbBeanLanguage> B getDefaultLanguage() {
        return SingleElements.<B>getBean(
                "SELECT id FROM %s WHERE %s=?".formatted(table, defaultLanguageField),
                stat -> stat.setBoolean(1, true),
                languageClass,
                dbAccess
        ).orElseThrow();
    }

    /**
     * Chooses the language of a user from the locales accepted by their browser
     * ({@code HttpServletRequest.getLocales()}).
     * @param locales the locales, in order of preference.
     * @param <B> the type of the language.
     * @return the language.
     * @see #getWorkingLanguage(List)
     */
    public <B extends DbBeanLanguage> B getWorkingLanguage(Enumeration<Locale> locales) {
        return getWorkingLanguage(Collections.list(locales));
    }

    /**
     * Chooses the language of a user from the locales they accept: the first locale whose full tag matches a
     * language, otherwise the first locale whose language matches a language without region, otherwise the default
     * language.
     * @param locales the locales, in order of preference.
     * @param <B> the type of the language.
     * @return the language.
     */
    @SuppressWarnings("unchecked")
    public <B extends DbBeanLanguage> B getWorkingLanguage(List<Locale> locales) {
        B language = null;
        for (var locale : locales) {
            if (language == null)
                language = (B) fromTag(getTag(locale)).orElse(null);
        }
        if (language == null) {
            for (var locale : locales) {
                if (language == null)
                    language = (B) fromTag(locale.getLanguage()).orElse(null);
            }
        }
        if (language == null)
            language = getDefaultLanguage();

        return language;
    }

    /**
     * Returns the bare language of a language: the language without region code.
     * @param language the language.
     * @return the bare language, or the language itself if it has no region or if its bare language does not exist.
     */
    public DbBeanLanguage getBareLanguage(DbBeanLanguage language) {
        if (language.isBareLanguage())
            return language;

        var bareLanguage = fromTag(language.getIso()).orElse(null);
        if (bareLanguage == null)
            return language;
        return bareLanguage;
    }

    /**
     * Orders languages so that one of them comes first.
     * @param firstLanguage the language that comes first.
     * @param otherLanguages the languages, in their order; firstLanguage can be among them.
     * @return a new list that starts with firstLanguage.
     */
    public List<DbBeanLanguage> orderLanguages(DbBeanLanguage firstLanguage, List<DbBeanLanguage> otherLanguages) {
        var languages = new ArrayList<DbBeanLanguage>();
        languages.add(firstLanguage);

        for (var language: otherLanguages)
            if (language.getId() != firstLanguage.getId())
                languages.add(language);

        return languages;
    }

    /**
     * Builds a {@link LanguageHelper}. The class of the languages and the database access are required.
     */
    public static class Builder {
        private String table = "languages";
        private String isoField = "iso";
        private String regionField = "region";
        private String defaultLanguageField = "default_language";
        private Class<? extends DbBeanLanguage> languageClass;
        private DbAccess dbAccess;

        /**
         * Sets the name of the languages table, {@code languages} by default.
         * @param table the name.
         * @return this builder.
         */
        public Builder table(String table) {
            this.table = table;
            return this;
        }

        /**
         * Sets the name of the ISO code field, {@code iso} by default.
         * @param isoField the name.
         * @return this builder.
         */
        public Builder isoField(String isoField) {
            this.isoField = isoField;
            return this;
        }

        /**
         * Sets the name of the region code field, {@code region} by default.
         * @param regionField the name.
         * @return this builder.
         */
        public Builder regionField(String regionField) {
            this.regionField = regionField;
            return this;
        }

        /**
         * Sets the name of the default language field, {@code default_language} by default.
         * @param defaultLanguageField the name.
         * @return this builder.
         */
        public Builder defaultLanguageField(String defaultLanguageField) {
            this.defaultLanguageField = defaultLanguageField;
            return this;
        }

        /**
         * Sets the class of the languages, which must have a constructor (long).
         * @param languageClass the class.
         * @return this builder.
         */
        public Builder languageClass(Class<? extends DbBeanLanguage> languageClass) {
            this.languageClass = languageClass;
            return this;
        }

        /**
         * Sets the database access.
         * @param dbAccess the database access.
         * @return this builder.
         */
        public Builder dbAccess(DbAccess dbAccess) {
            this.dbAccess = dbAccess;
            return this;
        }

        /**
         * Creates the helper.
         * @return the helper.
         * @throws NullPointerException if a name, the class of the languages or the database access is null.
         */
        public LanguageHelper build() {
            if (table == null)
                throw new NullPointerException("table is null");
            if (isoField == null)
                throw new NullPointerException("isoField is null");
            if (regionField == null)
                throw new NullPointerException("regionField is null");
            if (languageClass == null)
                throw new NullPointerException("language class is null");
            if (defaultLanguageField == null)
                throw new NullPointerException("defaultLanguageField is null");
            if (dbAccess == null)
                throw new NullPointerException("dbAccess is null");

            return new LanguageHelper(table, isoField, regionField, defaultLanguageField, languageClass, dbAccess);
        }
    }

}
