package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 验证魔法饼干的默认属性、负重加成及其作为 Item 的继承关系。
 */
class MagicCookieTest
{
    @Test
    void defaultCookieHasExpectedProperties()
    {
        MagicCookie cookie = new MagicCookie();

        assertInstanceOf(Item.class, cookie);
        assertEquals("cookie", cookie.getName());
        assertEquals(1, cookie.getWeight());
        assertEquals(5, cookie.getCapacityBonus());
        assertEquals(MagicCookie.DEFAULT_CAPACITY_BONUS, cookie.getCapacityBonus());
        assertTrue(cookie.getDescription().contains("magic cookie"));
        assertTrue(cookie.getDisplayText().contains("cookie - "));
    }

    @Test
    void acceptsCustomDescriptionWeightAndBonus()
    {
        MagicCookie cookie = new MagicCookie("bigcookie", "a larger magic cookie", 2, 9);

        assertEquals("bigcookie", cookie.getName());
        assertEquals(2, cookie.getWeight());
        assertEquals(9, cookie.getCapacityBonus());
    }

    @Test
    void rejectsNonPositiveCapacityBonus()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new MagicCookie("cookie", "a magic cookie", 1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new MagicCookie("cookie", "a magic cookie", 1, -5));
    }
}
