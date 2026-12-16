package org.beanmaker.v2.runtime.dbutil;

import org.beanmaker.v2.database.sql.DbAccess;
import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.DbBeanEditorInterface;
import org.beanmaker.v2.runtime.DbBeanParameters;
import org.beanmaker.v2.runtime.DbBeanInterface;

import org.beanmaker.v2.util.Strings;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Functions for beans identified by a unique code: code format checks, standardized codes, and look-ups by code.
 * <p>
 * The look-ups exist in four variants: with the default {@code code} field or a named one, and through a
 * {@link DbAccess} or inside a {@link DbTransaction}. The {@code Versioned} variants return the latest version of
 * a versioned bean: the record with the highest {@code bean_version} for the code.
 */
public final class Codes {

    /**
     * The characters allowed in standardized codes: lower case ASCII letters, digits, underscore and hyphen.
     */
    public static final String STANDARD_CODE_CHARACTERS = "abcdefghijklmnopqrstuvwxyz0123456789_-";

    /**
     * A code of 4 to 20 standard characters.
     */
    public static final Pattern SHORT_VALIDATION_PATTERN = Pattern.compile("[a-z0-9_-]{4,20}");
    /**
     * A code of 4 to 64 standard characters.
     */
    public static final Pattern LONG_VALIDATION_PATTERN = Pattern.compile("[a-z0-9_-]{4,64}");

    private Codes() { }

    /**
     * Checks whether a code matches a regular expression.
     * @param code the code.
     * @param regex the regular expression, which must match the whole code.
     * @return true if the code matches.
     */
    public static boolean validateFormat(String code, String regex) {
        return Pattern.compile(regex).matcher(code).matches();
    }

    /**
     * Checks whether a code matches a pattern.
     * @param code the code.
     * @param pattern the pattern, which must match the whole code.
     * @return true if the code matches.
     */
    public static boolean validateFormat(String code, Pattern pattern) {
        return pattern.matcher(code).matches();
    }

    /**
     * Returns the bean with a code.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return getBean(beanClass, parameters, "code", code, dbAccess);
    }

    /**
     * Returns the latest version of the versioned bean with a code.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getVersionedBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return getVersionedBean(beanClass, parameters, "code", code, dbAccess);
    }

    /**
     * Returns the bean with a code, in a given field.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return SingleElements.getBean(
                getQuery(parameters, codeField, false),
                stat -> stat.setString(1, code),
                beanClass,
                dbAccess
        );
    }

    /**
     * Returns the latest version of the versioned bean with a code, in a given field.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getVersionedBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return SingleElements.getBean(
                getQuery(parameters, codeField, true),
                stat -> stat.setString(1, code),
                beanClass,
                dbAccess
        );
    }

    /**
     * Returns the bean with a code, inside a transaction.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return getBean(beanClass, parameters, "code", code, transaction);
    }

    /**
     * Returns the latest version of the versioned bean with a code, inside a transaction.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getVersionedBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return getVersionedBean(beanClass, parameters, "code", code, transaction);
    }

    /**
     * Returns the bean with a code, in a given field, inside a transaction.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return SingleElements.getBean(
                getQuery(parameters, codeField, false),
                stat -> stat.setString(1, code),
                beanClass,
                transaction
        );
    }

    /**
     * Returns the latest version of the versioned bean with a code, in a given field, inside a transaction.
     * @param beanClass the class of the bean, which must have a constructor (long) or (long, DbTransaction).
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <B> the type of the bean.
     * @return the bean, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <B extends DbBeanInterface> Optional<B> getVersionedBean(
            Class<? extends DbBeanInterface> beanClass,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return SingleElements.getBean(
                getQuery(parameters, codeField, true),
                stat -> stat.setString(1, code),
                beanClass,
                transaction
        );
    }

    private static String getQuery(DbBeanParameters parameters, String codeField, boolean versioned) {
        if (versioned)
            return "SELECT id, bean_version FROM " + parameters.getDatabaseTableName()
                    + " WHERE " + codeField + "=? ORDER BY bean_version DESC LIMIT 1";

        return "SELECT id FROM " + parameters.getDatabaseTableName() + " WHERE " + codeField + "=?";
    }

    /**
     * Loads the bean with a code into an editor.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return getEditor(returnedEditor, parameters, "code", code, dbAccess);
    }

    /**
     * Loads the latest version of the versioned bean with a code into an editor.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getVersionedEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return getVersionedEditor(returnedEditor, parameters, "code", code, dbAccess);
    }

    /**
     * Loads the bean with a code into an editor, in a given field.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return SingleElements.getEditor(
                getQuery(parameters, codeField, false),
                stat -> stat.setString(1, code),
                returnedEditor,
                dbAccess
        );
    }

    /**
     * Loads the latest version of the versioned bean with a code into an editor, in a given field.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getVersionedEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return SingleElements.getEditor(
                getQuery(parameters, codeField, true),
                stat -> stat.setString(1, code),
                returnedEditor,
                dbAccess
        );
    }

    /**
     * Loads the bean with a code into an editor, inside a transaction.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return getEditor(returnedEditor, parameters, "code", code, transaction);
    }

    /**
     * Loads the latest version of the versioned bean with a code into an editor, inside a transaction.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getVersionedEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return getVersionedEditor(returnedEditor, parameters, "code", code, transaction);
    }

    /**
     * Loads the bean with a code into an editor, in a given field, inside a transaction.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return SingleElements.getEditor(
                getQuery(parameters, codeField, false),
                stat -> stat.setString(1, code),
                returnedEditor,
                transaction
        );
    }

    /**
     * Loads the latest version of the versioned bean with a code into an editor, in a given field, inside a
     * transaction.
     * @param returnedEditor the editor in which the bean is loaded.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @param <E> the type of the editor.
     * @return the editor, or an empty Optional if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static <E extends DbBeanEditorInterface> Optional<E> getVersionedEditor(
            E returnedEditor,
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return SingleElements.getEditor(
                getQuery(parameters, codeField, true),
                stat -> stat.setString(1, code),
                returnedEditor,
                transaction
        );
    }

    /**
     * Returns the ID of the bean with a code.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getId(
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return getId(parameters, "code", code, dbAccess);
    }

    /**
     * Returns the ID of the latest version of the versioned bean with a code.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getVersionedId(
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return getVersionedId(parameters, "code", code, dbAccess);
    }

    /**
     * Returns the ID of the bean with a code, in a given field.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getId(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return SingleElements.getID(
                getQuery(parameters, codeField, false),
                stat -> stat.setString(1, code),
                dbAccess
        );
    }

    /**
     * Returns the ID of the latest version of the versioned bean with a code, in a given field.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getVersionedId(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return SingleElements.getID(
                getQuery(parameters, codeField, true),
                stat -> stat.setString(1, code),
                dbAccess
        );
    }

    /**
     * Returns the ID of the bean with a code, inside a transaction.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getId(
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return getId(parameters, "code", code, transaction);
    }

    /**
     * Returns the ID of the latest version of the versioned bean with a code, inside a transaction.
     * <p>
     * Unlike the variants that use a DbAccess, this one does not select the latest version: it throws an
     * IllegalStateException if several versions have the code.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getVersionedId(
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return getVersionedId(parameters, "code", code, transaction);
    }

    /**
     * Returns the ID of the bean with a code, in a given field, inside a transaction.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getId(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return SingleElements.getID(
                getQuery(parameters, codeField, false),
                stat -> stat.setString(1, code),
                transaction
        );
    }

    /**
     * Returns the ID of the latest version of the versioned bean with a code, in a given field, inside a transaction.
     * <p>
     * Unlike the variants that use a DbAccess, this one does not select the latest version: it throws an
     * IllegalStateException if several versions have the code.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return the ID, or 0 if no bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static long getVersionedId(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return SingleElements.getID(
                getQuery(parameters, codeField, false),
                stat -> stat.setString(1, code),
                transaction
        );
    }

    /**
     * Checks whether a bean has a code.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isPresent(
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return isPresent(parameters, "code", code, dbAccess);
    }

    /**
     * Checks whether a versioned bean has a code.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param dbAccess the database access.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isVersionedBeanPresent(
            DbBeanParameters parameters,
            String code,
            DbAccess dbAccess)
    {
        return isVersionedBeanPresent(parameters, "code", code, dbAccess);
    }

    /**
     * Checks whether a bean has a code, in a given field.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isPresent(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return getId(parameters, codeField, code, dbAccess) > 0;
    }

    /**
     * Checks whether a versioned bean has a code, in a given field.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param dbAccess the database access.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isVersionedBeanPresent(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbAccess dbAccess)
    {
        return getVersionedId(parameters, codeField, code, dbAccess) > 0;
    }

    /**
     * Checks whether a bean has a code, inside a transaction.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isPresent(
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return isPresent(parameters, "code", code, transaction);
    }

    /**
     * Checks whether a versioned bean has a code, inside a transaction.
     * <p>
     * Unlike the variants that use a DbAccess, this one does not select the latest version: it throws an
     * IllegalStateException if several versions have the code.
     * @param parameters the parameters of the bean, which give its table.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isVersionedBeanPresent(
            DbBeanParameters parameters,
            String code,
            DbTransaction transaction)
    {
        return isVersionedBeanPresent(parameters, "code", code, transaction);
    }

    /**
     * Checks whether a bean has a code, in a given field, inside a transaction.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isPresent(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return getId(parameters, codeField, code, transaction) > 0;
    }

    /**
     * Checks whether a versioned bean has a code, in a given field, inside a transaction.
     * <p>
     * Unlike the variants that use a DbAccess, this one does not select the latest version: it throws an
     * IllegalStateException if several versions have the code.
     * @param parameters the parameters of the bean, which give its table.
     * @param codeField the name of the code field.
     * @param code the code.
     * @param transaction the transaction, which is not committed.
     * @return true if a bean has the code.
     * @throws IllegalStateException if several beans have the code.
     */
    public static boolean isVersionedBeanPresent(
            DbBeanParameters parameters,
            String codeField,
            String code,
            DbTransaction transaction)
    {
        return getVersionedId(parameters, codeField, code, transaction) > 0;
    }

    /*public static void adjustCopyCode(DbBeanEditorWithUniqueCode copy) {
        copy.setCode(copy.getCode() + "_copy");
        if (!copy.isCodeUnique()) {
            String baseCode = copy.getCode();
            int index = 2;
            do {
                copy.setCode(baseCode + index);
                ++index;
            } while (!copy.isCodeUnique());
        }
    }*/

    /**
     * Creates a standardized code from a text: accents are removed, letters are put in lower case, and characters
     * that are not in {@link #STANDARD_CODE_CHARACTERS} are replaced.
     * @param source the text.
     * @return the code.
     * @see Strings#replaceUnknownChars(String, String)
     */
    public static String createStandardizedCode(String source) {
        return Strings.replaceUnknownChars(Strings.removeAccents(source).toLowerCase(), STANDARD_CODE_CHARACTERS);
    }

    /**
     * Replaces the codes of beans with their standardized version and saves the beans. The transaction is committed
     * at the end, or rolled back if an exception occurs.
     * @param beans the editors of the beans.
     * @param dbTransaction the transaction.
     */
    public static void standardizeCodes(List<DbBeanEditorInterface> beans, DbTransaction dbTransaction) {
        Transactions.wrap(
                transaction -> {
                    for (var bean : beans) {
                        bean.setCode(createStandardizedCode(bean.getCode()));
                        bean.updateDB(transaction);
                    }
                },
                dbTransaction
        );
    }

}
