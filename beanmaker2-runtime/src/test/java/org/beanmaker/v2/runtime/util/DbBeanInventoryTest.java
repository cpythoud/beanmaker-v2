package org.beanmaker.v2.runtime.util;

import org.beanmaker.v2.runtime.DbBeanInterface;
import org.beanmaker.v2.runtime.DbBeanLanguage;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SuppressWarnings("removal")
class DbBeanInventoryTest {

    private record TestBean(long getId, String name) implements DbBeanInterface {

        @Override
        public String getNameForIdNamePairsAndTitles(DbBeanLanguage language) {
            return name;
        }
    }

    private static class TestInventory extends DbBeanInventory<TestBean> {

        List<TestBean> getListByName() {
            return getOrderedList(TestBean::name);
        }
    }

    @Test
    void orderedListKeepsBeansWithTheSameKey() {
        var a2 = new TestBean(2, "a");
        var a3 = new TestBean(3, "a");
        var a10 = new TestBean(10, "a");
        var b1 = new TestBean(1, "b");

        var inventory = new TestInventory();
        inventory.addAll(List.of(b1, a10, a3));
        inventory.add(a2);
        inventory.add(new TestBean(2, "a"));

        assertEquals(4, inventory.getCount());
        assertEquals(List.of(a2, a3, a10, b1), inventory.getListByName());
    }

}
