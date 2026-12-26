package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * 验证物品值对象的属性读取、展示格式和构造参数校验。
 */
class ItemTest
{
    @Test
    void exposesNameDescriptionAndWeight()
    {
        Item item = new Item("map", "a folded campus map", 1);

        assertEquals("map", item.getName());
        assertEquals("a folded campus map", item.getDescription());
        assertEquals(1, item.getWeight());
    }

    @Test
    void formatsDisplayTextForLists()
    {
        Item item = new Item("monitor", "a bulky CRT monitor", 6);

        assertEquals("monitor (6 kg)", item.toString());
        assertEquals("monitor - a bulky CRT monitor (6 kg)", item.getDisplayText());
    }

    @Test
    void rejectsBlankNameOrDescription()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item(null, "a thing", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item(" ", "a thing", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("thing", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("thing", "", 1));
    }

    @Test
    void rejectsNonPositiveWeight()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("feather", "a white feather", 0));
        assertThrows(IllegalArgumentException.class, () -> new Item("feather", "a white feather", -1));
    }
}
