package org.beanmaker.v2.runtime;

import org.beanmaker.v2.codegen.html.TrTag;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeanFilterValueTest {

    private static final String SID = "a1B2c3D4e5F6g7H8i9J0k1L2m";
    private static final String ZERO_FILLED_ID = "000000000000000042";

    private static class TestLocalization extends DbBeanLocalization {

        TestLocalization() {
            super(null, "test", "Test", null);
        }

        @Override
        public String getLabel(String coreLabelName) {
            return coreLabelName;
        }
    }

    private static class TestTable extends BaseMasterTableView {

        TestTable() {
            super("test", new TestLocalization());
        }

        @Override
        protected List<TrTag> getData() {
            return List.of();
        }

        @Override
        protected long getLineCount() {
            return 0;
        }

        @Override
        protected <B extends DbBeanInterface> void addDataToLine(TrTag line, B bean) { }

        @Override
        protected <B extends DbBeanInterface> boolean okToDelete(B bean) {
            return false;
        }
    }

    private static class TestBean implements DbBeanInterface {

        private final long id;

        TestBean(long id) {
            this.id = id;
        }

        @Override
        public long getId() {
            return id;
        }

        @Override
        public String getNameForIdNamePairsAndTitles(DbBeanLanguage language) {
            return "name";
        }
    }

    private static class TestBeanWithSid extends TestBean {

        private final String sid;

        TestBeanWithSid(long id, String sid) {
            super(id);
            this.sid = sid;
        }

        @Override
        public String getSid() {
            return sid;
        }

        @Override
        public String getIdOrSid() {
            return sid;
        }
    }

    private static String getCellFilterValue(DbBeanInterface bean) {
        return MasterTableCellDefinition
                .createBeanValueCellDefinition("field", bean, (DbBeanLanguage) null, 18)
                .filteringValue();
    }

    private static void assertOptionAndCellMatch(String expectedValue, DbBeanInterface bean) {
        assertEquals(expectedValue, getCellFilterValue(bean));

        String html = new TestTable()
                .getAdvancedSelectFilterCell("field", List.of(new IdNamePair(bean.getIdOrSid(), "name")))
                .toString();
        assertTrue(html.contains("value=\"" + expectedValue + "\""), html);
    }

    @Test
    void beansWithoutSidAreFilteredOnTheirZeroFilledId() {
        assertOptionAndCellMatch(ZERO_FILLED_ID, new TestBean(42));
    }

    @Test
    void beansWithSidAreFilteredOnTheirSid() {
        assertOptionAndCellMatch(SID, new TestBeanWithSid(42, SID));
    }

    @Test
    void newBeansWithoutSidYetAreFilteredOnZero() {
        assertEquals("0".repeat(18), getCellFilterValue(new TestBeanWithSid(0, null)));
        assertEquals("0".repeat(18), getCellFilterValue(new TestBeanWithSid(0, "")));
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedPairCellAcceptsSids() {
        String html = new TestTable().getTableCell("field", new IdNamePair(SID, "name")).toString();
        assertTrue(html.contains("data-filter-value=\"" + SID + "\""), html);
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedPairCellEscapesTheName() {
        var pair = new IdNamePair(42, "Foo & <b>\"Bar\"</b>");
        var table = new TestTable();

        for (String html: List.of(
                table.getTableCell("field", pair).toString(),
                table.getTableCell("field", pair, "extra").toString()))
        {
            assertTrue(html.contains("Foo &amp; &lt;b&gt;&quot;Bar&quot;&lt;/b&gt;"), html);
            assertFalse(html.contains("<b>"), html);
            assertTrue(html.contains("data-filter-value=\"" + ZERO_FILLED_ID + "\""), html);
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    void deprecatedPairCellAcceptsNullNames() {
        String html = new TestTable().getTableCell("field", new IdNamePair(42, null)).toString();
        assertTrue(html.contains("data-filter-value=\"" + ZERO_FILLED_ID + "\""), html);
    }

    @Test
    void emptyIdentifiersAreRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> MasterTableCellDefinition.getBeanFilteringValue("", 18));
    }

}
