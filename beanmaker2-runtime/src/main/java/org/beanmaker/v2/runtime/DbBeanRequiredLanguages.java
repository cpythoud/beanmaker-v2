package org.beanmaker.v2.runtime;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * The languages in which the text of a <i>Label</i> field is required, returned by the parameters of a bean.
 */
public class DbBeanRequiredLanguages {

    private final Set<DbBeanLanguage> languages;

    /**
     * Creates an empty set: no language is required.
     */
    public DbBeanRequiredLanguages() {
        languages = new HashSet<>();
    }

    /**
     * Creates a set of required languages.
     * @param languages the languages.
     */
    public DbBeanRequiredLanguages(DbBeanLanguage... languages) {
        this(languages.length == 0 ? Collections.emptyList() : Arrays.asList(languages));
    }

    /**
     * Creates a set of required languages.
     * @param languages the languages.
     */
    public DbBeanRequiredLanguages(Collection<DbBeanLanguage> languages) {
        this.languages = new HashSet<>(languages);
    }

    /**
     * Creates a copy of a set of required languages.
     * @param requiredLanguages the set to copy.
     */
    public DbBeanRequiredLanguages(DbBeanRequiredLanguages requiredLanguages) {
        languages = new HashSet<>(requiredLanguages.languages);
    }

    /**
     * Checks whether a language is required.
     * @param dbBeanLanguage the language.
     * @return true if it is required.
     */
    public boolean isRequired(DbBeanLanguage dbBeanLanguage) {
        return languages.contains(dbBeanLanguage);
    }

    /**
     * {@return the required languages, in an unmodifiable set}
     */
    public Set<DbBeanLanguage> getLanguageSet() {
        return Collections.unmodifiableSet(languages);
    }

}
