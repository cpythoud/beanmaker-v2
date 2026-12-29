package org.beanmaker.v2.runtime.csv;

import org.beanmaker.v2.database.sql.DbTransaction;

import org.beanmaker.v2.runtime.DbBeanEditor;
import org.beanmaker.v2.runtime.DbBeanEditorInterface;
import org.beanmaker.v2.runtime.DbBeanParameters;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;

import java.lang.reflect.Proxy;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests how CSV imports read the IDs and the item orders of the records.
 */
class BeanImportBaseTest {

    @TempDir
    Path directory;

    /** Never used by the tests, but required by the constructor of the import. */
    public static class StubEditor extends DbBeanEditor {

        public StubEditor() {
            super(createStubParameters());
        }

        private static DbBeanParameters createStubParameters() {
            return (DbBeanParameters) Proxy.newProxyInstance(
                    DbBeanParameters.class.getClassLoader(),
                    new Class<?>[] { DbBeanParameters.class },
                    (proxy, method, arguments) -> null
            );
        }

        @Override
        public void setId(long id, DbTransaction transaction) { }

        @Override
        public void setIdOrSid(String idOrSid, DbTransaction transaction) { }

        @Override
        protected long createRecord(DbTransaction transaction) {
            throw new AssertionError("Must not be called");
        }

        @Override
        protected void updateRecord(DbTransaction transaction) {
            throw new AssertionError("Must not be called");
        }

        @Override
        protected boolean isDataOK(DbTransaction transaction) {
            return false;
        }

        @Override
        public void reset(DbTransaction transaction) { }

        @Override
        protected DbTransaction createDBTransaction() {
            throw new AssertionError("Must not be called");
        }

        @Override
        public DbBeanEditorInterface duplicate(DbTransaction transaction) {
            throw new UnsupportedOperationException();
        }
    }

    private static class TestImport extends BeanImportBase {

        TestImport(DataFile dataFile) {
            super(dataFile, StubEditor.class, "id", "idFamily", "itemOrder");
        }

        @Override
        protected void setFields(DataEntry dataEntry) { }

        List<Long> retrieveIds() {
            return StreamSupport.stream(getDataEntries().spliterator(), false).map(this::retrieveId).toList();
        }
    }

    private TestImport createImport(String... lines) throws IOException {
        var file = directory.resolve("data.csv");
        Files.write(file, List.of(lines));
        return new TestImport(DataFile.Builder.create(file).build());
    }

    @Test
    void emptyIdMeansNewBean() throws IOException {
        assertEquals(List.of(12L, 0L), createImport("id,code", "12,A", ",B").retrieveIds());
    }

    @Test
    void missingIdColumnIsAnError() throws IOException {
        var csvImport = createImport("code", "A");
        assertThrows(IllegalArgumentException.class, csvImport::retrieveIds);
    }

    @Test
    void idColumnCanBeMapped() throws IOException {
        var csvImport = createImport("ID,code", "12,A", ",B");
        csvImport.getFieldToHeaderMap().put("id", "ID");
        assertEquals(List.of(12L, 0L), csvImport.retrieveIds());
    }

    @Test
    void referencesAndItemOrdersFollowTheMapping() throws IOException {
        var csvImport = createImport("family,order", "3,5", ",");
        csvImport.getFieldToHeaderMap().put("idFamily", "family");
        csvImport.getFieldToHeaderMap().put("itemOrder", "order");

        var entries = csvImport.getDataEntries().getData();
        assertEquals(3L, csvImport.getIdBean(entries.get(0), "idFamily"));
        assertEquals(5L, csvImport.getItemOrder(entries.get(0), "itemOrder"));
        assertEquals(0L, csvImport.getIdBean(entries.get(1), "idFamily"));
        assertEquals(0L, csvImport.getItemOrder(entries.get(1), "itemOrder"));
    }

}
