package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbAccess;

import org.beanmaker.v2.util.Dates;

import rodeo.password.pgencheck.CharacterGroups;
import rodeo.password.pgencheck.PasswordMaker;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import java.sql.ResultSet;

/**
 * Protects bean IDs with 32-character random codes, stored in a separate table with the fields {@code protected_id},
 * {@code code} and {@code creation_date}.
 * <p>
 * This is an older mechanism, kept for compatibility. Use SIDs in new code (see {@link SidManager}).
 * @param <B> the type of the protected beans.
 */
public class DbBeanProtectedIdManager<B extends DbBeanWithProtectedIdInterface> {

    private static final PasswordMaker CODE_GENERATOR =
            PasswordMaker.factory()
                    .setLength(32)
                    .addCharGroup(CharacterGroups.UPPER_CASE)
                    .addCharGroup(CharacterGroups.LOWER_CASE)
                    .addCharGroup(CharacterGroups.DIGITS)
                    .create();

    private final DbAccess dbAccess;
    private final String table;
    private final MethodHandle beanConstructorHandle;

    /**
     * Creates a manager.
     * @param dbAccess the database access.
     * @param table the table that stores the codes.
     * @param beanClass the class of the beans, which must have a public constructor that takes an ID.
     * @throws RuntimeException if the bean class has no accessible constructor that takes a {@code long}.
     */
    public DbBeanProtectedIdManager(DbAccess dbAccess, String table, Class<B> beanClass) {
        this.dbAccess = dbAccess;
        this.table = table;

        var lookup = MethodHandles.lookup();
        var constructor = MethodType.methodType(void.class, long.class);
        try {
            beanConstructorHandle = lookup.findConstructor(beanClass, constructor);
        } catch (NoSuchMethodException | IllegalAccessException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Returns the code of a bean, created if it does not exist yet.
     * @param bean the bean.
     * @return the code.
     */
    public String getCode(B bean) {
        return getCode(bean.getId());
    }

    /**
     * Returns the code of a bean, created if it does not exist yet.
     * @param id the ID of the bean.
     * @return the code.
     */
    public String getCode(long id) {
        String code = getCodeFromDB(id);

        if (code == null)
            code = createCode(id);

        return code;
    }

    /**
     * Returns the ID of the bean protected by a code.
     * @param code the code.
     * @return the ID, or 0 if the code does not exist.
     */
    public long getId(String code) {
        return getIdFromDB(code);
    }

    /**
     * Checks whether a code protects a bean.
     * @param bean the bean.
     * @param code the code.
     * @return true if the code protects the bean.
     */
    public boolean matchesProtectionCode(B bean, String code) {
        return codeMatchesId(code, bean.getId());
    }

    /**
     * Checks whether a code protects the bean with a given ID.
     * @param code the code.
     * @param id the ID of the bean.
     * @return true if the code protects the bean.
     */
    public boolean codeMatchesId(String code, long id) {
        return getId(code) == id;
    }

    /**
     * Creates the bean protected by a code.
     * @param code the code.
     * @return the bean.
     * @throws RuntimeException if the bean cannot be created, for example because the code does not exist.
     */
    public B initFromCode(String code) {
        try {
            return (B) beanConstructorHandle.invokeWithArguments(getId(code));
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    private String getCodeFromDB(long id) {
        return dbAccess.processQuery(
                "SELECT code FROM " + table + " WHERE protected_id=?",
                stat -> stat.setLong(1, id),
                rs -> {
                    if (rs.next())
                        return rs.getString(1);

                    return null;
                }
        );
    }

    private String createCode(long id) {
        String code = CODE_GENERATOR.create();

        if (!exists(code))
            dbAccess.processUpdate(
                    "INSERT INTO " + table + " (protected_id, code, creation_date) VALUES (?, ?, ?)",
                    stat -> {
                        stat.setLong(1, id);
                        stat.setString(2, code);
                        stat.setTimestamp(3, Dates.getCurrentTimestamp());
                    }
            );

        return code;
    }

    private boolean exists(String code) {
        return dbAccess.processQuery(
                "SELECT protected_id FROM " + table + " WHERE code=?",
                stat -> stat.setString(1, code),
                ResultSet::next
        );
    }

    private long getIdFromDB(String code) {
        return dbAccess.processQuery(
                "SELECT protected_id FROM " + table + " WHERE code=?",
                stat -> stat.setString(1, code),
                rs -> {
                    if (rs.next())
                        return rs.getLong(1);

                    return 0L;
                }
        );
    }

}
