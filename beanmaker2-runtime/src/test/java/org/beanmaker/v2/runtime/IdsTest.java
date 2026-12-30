package org.beanmaker.v2.runtime;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdsTest {

    private record TestBean(long id) implements DbBeanInterface {

        @Override
        public long getId() {
            return id;
        }

        @Override
        public String getNameForIdNamePairsAndTitles(DbBeanLanguage language) {
            return "name";
        }
    }

    private static void assertInvalid(String aggregatedIds) {
        assertThrows(
                IllegalArgumentException.class,
                () -> Ids.getIdSet(aggregatedIds, ",", false),
                "\"" + aggregatedIds + "\"");
    }

    @Test
    void validIdsAreRead() {
        assertEquals(Set.of(3L, 7L, 12L), Ids.getIdSet("12,3,7,3", ",", false));
        assertEquals(Set.of(3L, 7L, 12L), Ids.getIdSet("12,3,7,3", ",", true));
    }

    @Test
    void aggregatedIdStringsCanBeReadBack() {
        var beans = List.of(new TestBean(12), new TestBean(3), new TestBean(7), new TestBean(3));
        String aggregatedIds = Ids.getAggregatedIdString(beans, "_");
        assertEquals("3_7_12", aggregatedIds);
        assertEquals(Ids.getIdSet(beans), Ids.getIdSet(aggregatedIds, "_", false));
    }

    @Test
    void negativeIdsAreRejected() {
        assertInvalid("-5");
        assertInvalid("3,-5,7");
    }

    @Test
    void otherInvalidValuesAreRejected() {
        for (String aggregatedIds: List.of("0", "3,0", "abc", "3,abc,7", "3,,7", "3, 7", ""))
            assertInvalid(aggregatedIds);
    }

    @Test
    void theExceptionGivesTheValueAndItsPosition() {
        var exception = assertThrows(IllegalArgumentException.class, () -> Ids.getIdSet("3,-5,7", ",", false));
        assertTrue(exception.getMessage().contains("#2"), exception.getMessage());
        assertTrue(exception.getMessage().contains("-5"), exception.getMessage());
    }

    @Test
    void negativeIdsAreSkippedInLenientMode() {
        assertEquals(Set.of(3L, 7L), Ids.getIdSet("3,-5,7", ",", true));
        assertEquals(Set.of(), Ids.getIdSet("-5", ",", true));
    }

    @Test
    void otherInvalidValuesAreSkippedInLenientMode() {
        assertEquals(Set.of(3L, 7L), Ids.getIdSet("3,0,abc,,7", ",", true));
        assertEquals(Set.of(), Ids.getIdSet("", ",", true));
    }

}
