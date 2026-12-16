/**
 * JDBC access for Beanmaker and for application code.
 * <br>
 * A {@link org.beanmaker.v2.database.sql.Db} provides connections:
 * {@link org.beanmaker.v2.database.sql.DbFromDataSource} in web applications,
 * {@link org.beanmaker.v2.database.sql.DbFromJDBCDriver} for tests and console applications.
 * Statements are run through a {@link org.beanmaker.v2.database.sql.DbExecutor}:
 * {@link org.beanmaker.v2.database.sql.DbAccess} for single statements in auto-commit mode, or
 * {@link org.beanmaker.v2.database.sql.DbTransaction} for several statements in one transaction.
 * <br>
 * All statements are prepared statements. The caller supplies callbacks, usually lambdas:
 * <ul>
 *     <li>{@link org.beanmaker.v2.database.sql.DbQuerySetup} sets the parameters of a statement;</li>
 *     <li>{@link org.beanmaker.v2.database.sql.DbQueryRetrieveData} builds a result from a ResultSet, and
 *     {@link org.beanmaker.v2.database.sql.DbQueryProcess} processes one without returning anything;</li>
 *     <li>{@link org.beanmaker.v2.database.sql.DbUpdates}, {@link org.beanmaker.v2.database.sql.DbQueries} and
 *     {@link org.beanmaker.v2.database.sql.DbQueriesNoReturn} receive the prepared statement itself, to run it
 *     several times.</li>
 * </ul>
 * Statements, result sets and (for DbAccess) connections are always closed by the library. Every SQLException is
 * rethrown as a {@link org.beanmaker.v2.database.sql.SqlRuntimeException}.
 * <br>
 * {@link org.beanmaker.v2.database.sql.SecureQuery} inserts table and column names known only at runtime in a
 * query, after validating them with the {@link org.beanmaker.v2.database.sql.SqlIdentifierPolicy} of the
 * {@link org.beanmaker.v2.database.sql.DbType}.
 */
package org.beanmaker.v2.database.sql;
