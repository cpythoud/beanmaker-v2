package org.beanmaker.v2.runtime;

import org.beanmaker.v2.database.sql.DbExecutor;
import org.beanmaker.v2.database.sql.DbTransaction;
import org.beanmaker.v2.database.sql.SecureQuery;

import org.beanmaker.v2.runtime.dbutil.SingleElements;

import org.beanmaker.v2.util.Strings;

import rodeo.password.pgencheck.CharacterGroups;
import rodeo.password.pgencheck.PasswordMaker;
import rodeo.password.pgencheck.RandomUIntGenerator;

import java.security.SecureRandom;

import java.sql.ResultSet;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Creates secure IDs (SIDs) and translates them into IDs.
 * <p>
 * A SID is a random string of 25 letters and digits, from a {@link SecureRandom}, that identifies a bean publicly
 * instead of its ID. It is stored in the {@code sid} field of the table.
 * @see DbBeanParameters#useSids()
 */
public final class SidManager {

    private static class SidUIntGenerator implements RandomUIntGenerator {

        private static final SecureRandom RANDOM = new SecureRandom();

        @Override
        public int getNextUInt(int max) {
            return random().nextInt(max);
        }

        @Override
        public Random random() {
            return RANDOM;
        }
    }

    private static final RandomUIntGenerator U_INT_GENERATOR = new SidUIntGenerator();

    private static final PasswordMaker SID_CREATOR =
            PasswordMaker.factory()
                    .addCharGroup(CharacterGroups.LOWER_CASE + CharacterGroups.UPPER_CASE, 1)
                    .addCharGroup(CharacterGroups.DIGITS)
                    .setLength(25)
                    .setRandomUIntGenerator(U_INT_GENERATOR)
                    .create();

    private SidManager() { }

    /**
     * {@return a new random SID, not checked for uniqueness}
     */
    public static String createSid() {
        return SID_CREATOR.create();
    }

    /**
     * Creates a SID that does not exist yet in a table.
     * @param dbExecutor the database access or transaction to use.
     * @param table the table.
     * @return the new SID.
     */
    public static String createUniqueSid(DbExecutor dbExecutor, String table) {
        String sid = createSid();
        while (sidExist(dbExecutor, table, sid))
            sid = createSid();
        return sid;
    }

    /**
     * Checks whether a SID exists in a table.
     * @param dbExecutor the database access or transaction to use.
     * @param table the table.
     * @param sid the SID.
     * @return true if a record of the table has this SID.
     */
    public static boolean sidExist(DbExecutor dbExecutor, String table, String sid) {
        return dbExecutor.processQuery(
                SecureQuery.builder("SELECT sid FROM [TABLE_1] WHERE sid=?").table(1, table).build(),
                stat -> stat.setString(1, sid),
                ResultSet::next
        );
    }

    /**
     * Checks whether a string that contains the ID or the SID of a bean is a SID: anything that is not a number. The
     * SIDs created by this class always contain at least one letter. The database is not accessed: the SID may not
     * exist.
     * @param idOrSid the ID or the SID, can be null.
     * @return true if idOrSid is a SID, false if it is a number (including 0, the ID of a new bean), null or blank.
     */
    public static boolean isSid(String idOrSid) {
        if (Strings.isEmpty(idOrSid))
            return false;

        try {
            Long.parseLong(idOrSid);
            return false;
        } catch (NumberFormatException nfex) {
            return true;
        }
    }

    /**
     * Returns the ID of a bean from a string that contains its ID or its SID. A string that is a strictly positive
     * number is an ID; anything else is looked up as a SID.
     * @param dbExecutor the database access or transaction to use.
     * @param idOrSid the ID or the SID.
     * @param parameters the parameters of the bean.
     * @return the ID, or 0 if no record has this SID.
     * @throws SidRequiredException if idOrSid is a numeric ID and the bean requires a SID.
     */
    public static long getId(DbExecutor dbExecutor, String idOrSid, DbBeanParameters parameters) {
        long id = Strings.getLongVal(idOrSid);
        if (id > 0) {
            if (parameters.requireSid())
                throw new SidRequiredException("SID required; numeric ID is not allowed: " + idOrSid);
            return id;
        }

        return SingleElements.getID(
                SecureQuery.builder("SELECT id FROM [TABLE_1] WHERE sid=?")
                        .table(1, parameters.getDatabaseTableName())
                        .build(),
                stat -> stat.setString(1, idOrSid),
                dbExecutor
        );
    }

    /**
     * Gives a SID to all the records of a table whose {@code sid} field is null or blank. Typically used after adding a
     * {@code sid} field to an existing table.
     * @param transaction the transaction to use; it is not committed.
     * @param table the table.
     */
    public static void createMissingSids(DbTransaction transaction, String table) {
        var ids = getIds(transaction, table, true);
        var existingSids = getExistingSids(transaction, table);
        createSids(transaction, table, ids, existingSids);
    }

    private static Set<Long> getIds(DbTransaction transaction, String table, boolean emptyOnly) {
        var query = SecureQuery.builder(
                "SELECT id FROM [TABLE_1]" + (emptyOnly ? " WHERE sid IS NULL OR TRIM(sid) = ''" : ""))
                .table(1, table)
                .build();

        return transaction.processQuery(
                query,
                rs -> {
                    var ids = new HashSet<Long>();
                    while (rs.next())
                        ids.add(rs.getLong(1));
                    return ids;
                }
        );
    }

    private static Set<String> getExistingSids(DbTransaction transaction, String table) {
        return transaction.processQuery(
                SecureQuery.builder("SELECT sid FROM [TABLE_1] WHERE sid IS NOT NULL").table(1, table).build(),
                rs -> {
                    var sids = new HashSet<String>();
                    while (rs.next())
                        sids.add(rs.getString(1));
                    return sids;
                }
        );
    }

    private static void createSids(DbTransaction transaction, String table, Set<Long> ids, Set<String> existingSids) {
        transaction.processUpdates(
                SecureQuery.builder("UPDATE [TABLE_1] SET sid=? WHERE id=?").table(1, table).build(),
                stat -> {
                    for (long id: ids) {
                        String sid = createSid();
                        while (existingSids.contains(sid))
                            sid = createSid();
                        stat.setString(1, sid);
                        stat.setLong(2, id);
                        stat.executeUpdate();
                        existingSids.add(sid);
                    }
                }
        );
    }

    /**
     * Gives a new SID to all the records of a table. Any SID used outside the application becomes invalid.
     * @param transaction the transaction to use; it is not committed.
     * @param table the table.
     */
    public static void resetAllSids(DbTransaction transaction, String table) {
        var ids = getIds(transaction, table, false);
        var existingSids = getExistingSids(transaction, table);
        createSids(transaction, table, ids, existingSids);
    }

    /**
     * Returns a SID, or "0" if it is empty, to be used where the HTML layer expects the identifier of a new bean.
     * @param sid the SID, can be null.
     * @return the SID, or "0".
     */
    public static String zeroOrSid(String sid) {
        if (Strings.isEmpty(sid))
            return "0";

        return sid;
    }

}
