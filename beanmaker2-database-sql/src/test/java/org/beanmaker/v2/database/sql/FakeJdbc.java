package org.beanmaker.v2.database.sql;

import javax.sql.DataSource;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal in-memory stand-ins for JDBC objects, built with dynamic proxies, to test the library without a database.
 * Only the methods used by the library are implemented; any other call throws UnsupportedOperationException.
 */
final class FakeJdbc {

    private FakeJdbc() { }

    static Db db(FakeConnection connection, DbType dbType) {
        return new Db() {
            @Override
            public Connection getConnection() {
                // * Like a pool: each call hands out an open connection, recorded in the same FakeConnection.
                connection.closed = false;
                return connection.proxy();
            }

            @Override
            public DbType getType() {
                return dbType;
            }
        };
    }

    static Db db(FakeConnection connection) {
        return db(connection, DbType.GENERIC_SQL);
    }

    static DataSource dataSource(FakeConnection connection) {
        return proxy(DataSource.class, (name, args) -> switch (name) {
            case "getConnection" -> connection.proxy();
            default -> unsupported(name);
        });
    }

    static final class FakeConnection {
        final List<FakeStatement> statements = new ArrayList<>();
        boolean autoCommit = true;
        boolean closed;
        int closeCount;
        int commitCount;
        int rollbackCount;
        SQLException failOnSetAutoCommit;
        SQLException failOnCommit;
        SQLException failOnClose;
        int updateCount = 1;
        List<Object> queryRows = List.of();
        List<Object> generatedKeys = List.of(42L);

        Connection proxy() {
            return FakeJdbc.proxy(Connection.class, (name, args) -> switch (name) {
                case "prepareStatement" -> prepare((String) args[0]);
                case "setAutoCommit" -> {
                    if (failOnSetAutoCommit != null)
                        throw failOnSetAutoCommit;
                    autoCommit = (Boolean) args[0];
                    yield null;
                }
                case "getAutoCommit" -> autoCommit;
                case "commit" -> {
                    if (failOnCommit != null)
                        throw failOnCommit;
                    ++commitCount;
                    yield null;
                }
                case "rollback" -> {
                    ++rollbackCount;
                    yield null;
                }
                case "close" -> {
                    ++closeCount;
                    closed = true;
                    if (failOnClose != null)
                        throw failOnClose;
                    yield null;
                }
                case "isClosed" -> closed;
                default -> unsupported(name);
            });
        }

        FakeStatement lastStatement() {
            return statements.getLast();
        }

        private PreparedStatement prepare(String sql) throws SQLException {
            if (closed)
                throw new SQLException("Connection closed");
            var statement = new FakeStatement(this, sql);
            statements.add(statement);
            return statement.proxy();
        }
    }

    static final class FakeStatement {
        final FakeConnection connection;
        final String sql;
        final Map<Integer, Object> parameters = new HashMap<>();
        boolean closed;
        int executeCount;
        FakeResultSet lastResultSet;

        FakeStatement(FakeConnection connection, String sql) {
            this.connection = connection;
            this.sql = sql;
        }

        PreparedStatement proxy() {
            return FakeJdbc.proxy(PreparedStatement.class, (name, args) -> switch (name) {
                case "setLong", "setInt", "setString" -> {
                    parameters.put((Integer) args[0], args[1]);
                    yield null;
                }
                case "executeUpdate" -> {
                    ++executeCount;
                    yield connection.updateCount;
                }
                case "executeQuery" -> {
                    ++executeCount;
                    yield resultSet(connection.queryRows);
                }
                case "getGeneratedKeys" -> resultSet(connection.generatedKeys);
                case "close" -> {
                    closed = true;
                    if (lastResultSet != null)
                        lastResultSet.closed = true;
                    yield null;
                }
                default -> unsupported(name);
            });
        }

        private ResultSet resultSet(List<Object> rows) {
            lastResultSet = new FakeResultSet(rows);
            return lastResultSet.proxy();
        }
    }

    static final class FakeResultSet {
        final List<Object> rows;
        int position = -1;
        boolean closed;

        FakeResultSet(List<Object> rows) {
            this.rows = rows;
        }

        ResultSet proxy() {
            return FakeJdbc.proxy(ResultSet.class, (name, args) -> switch (name) {
                case "next" -> {
                    checkOpen();
                    yield ++position < rows.size();
                }
                case "getLong" -> {
                    checkOpen();
                    if (position < 0 || position >= rows.size())
                        throw new SQLException("No current row");
                    yield ((Number) rows.get(position)).longValue();
                }
                case "getString" -> {
                    checkOpen();
                    yield String.valueOf(rows.get(position));
                }
                case "close" -> {
                    closed = true;
                    yield null;
                }
                default -> unsupported(name);
            });
        }

        private void checkOpen() throws SQLException {
            if (closed)
                throw new SQLException("ResultSet closed");
        }
    }

    @FunctionalInterface
    interface Handler {
        Object handle(String name, Object[] args) throws Throwable;
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, Handler handler) {
        InvocationHandler invocationHandler = (proxy, method, args) -> switch (method.getName()) {
            case "toString" -> "Fake" + type.getSimpleName();
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> handler.handle(method.getName(), args);
        };
        return (T) Proxy.newProxyInstance(FakeJdbc.class.getClassLoader(), new Class<?>[] { type }, invocationHandler);
    }

    private static Object unsupported(String name) {
        throw new UnsupportedOperationException(name);
    }

}
