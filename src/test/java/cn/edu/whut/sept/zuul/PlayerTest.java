package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 验证玩家位置、负重上限、背包增删和容器不可变性。
 */
class PlayerTest
{
    private final Room start = new Room("at the start");
    private final Item map = new Item("map", "a folded campus map", 1);
    private final Item monitor = new Item("monitor", "a bulky CRT monitor", 6);
    private final Item cable = new Item("cable", "a coiled network cable", 2);

    @Test
    void newPlayerStartsAtTheGivenRoomWithAnEmptyInventory()
    {
        Player player = new Player("Explorer", start, 8);

        assertEquals("Explorer", player.getName());
        assertSame(start, player.getCurrentRoom());
        assertEquals(8, player.getCarryingCapacity());
        assertEquals(0, player.getTotalWeight());
        assertEquals(8, player.getRemainingCapacity());
        assertTrue(player.getInventory().isEmpty());
        assertNull(player.findItem("map"));
        assertNull(player.removeItem("map"));
    }

    @Test
    void carriesMultipleItemsAndUpdatesWeightAndRemainingCapacity()
    {
        Player player = new Player("Explorer", start, 8);

        assertTrue(player.addItem(map));
        assertTrue(player.addItem(monitor));

        assertEquals(7, player.getTotalWeight());
        assertEquals(1, player.getRemainingCapacity());
        assertEquals(List.of(map, monitor), player.getInventory());
        assertSame(map, player.findItem("map"));
        assertFalse(player.canCarry(cable));
    }

    @Test
    void allowsTotalWeightToEqualCapacityExactly()
    {
        Player player = new Player("Explorer", start, 8);

        assertTrue(player.addItem(map));
        assertTrue(player.addItem(monitor));
        assertTrue(player.addItem(new Item("stamp", "a brass office stamp", 1)));

        assertEquals(8, player.getTotalWeight());
        assertEquals(0, player.getRemainingCapacity());
        assertFalse(player.canCarry(new Item("leaf", "a dry leaf", 1)));
    }

    @Test
    void rejectsOverweightItemWithoutChangingInventory()
    {
        Player player = new Player("Explorer", start, 8);
        player.addItem(map);
        player.addItem(monitor);

        assertFalse(player.addItem(cable));

        assertEquals(7, player.getTotalWeight());
        assertEquals(List.of(map, monitor), player.getInventory());
        assertNull(player.findItem("cable"));
    }

    @Test
    void zeroCapacityAcceptsNoItem()
    {
        Player player = new Player("Explorer", start, 0);

        assertFalse(player.addItem(map));
        assertTrue(player.getInventory().isEmpty());
    }

    @Test
    void removesTheFirstItemWithMatchingName()
    {
        Player player = new Player("Explorer", start, 8);
        Item first = new Item("apple", "a red apple", 1);
        Item second = new Item("apple", "a green apple", 1);
        player.addItem(first);
        player.addItem(second);

        assertSame(first, player.removeItem("apple"));
        assertEquals(List.of(second), player.getInventory());
        assertNull(player.removeItem("missing"));
        assertNull(player.removeItem(null));
    }

    @Test
    void inventoryIsReadOnlySnapshot()
    {
        Player player = new Player("Explorer", start, 8);
        player.addItem(map);
        List<Item> snapshot = player.getInventory();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(cable));
        player.addItem(cable);
        assertEquals(1, snapshot.size());
        assertEquals(2, player.getInventory().size());
    }

    @Test
    void movesToAnotherRoom()
    {
        Player player = new Player("Explorer", start, 8);
        Room next = new Room("in a hall");

        player.moveTo(next);

        assertSame(next, player.getCurrentRoom());
        assertThrows(NullPointerException.class, () -> player.moveTo(null));
    }

    @Test
    void rejectsInvalidConstructorAndItemArguments()
    {
        assertThrows(IllegalArgumentException.class, () -> new Player(null, start, 8));
        assertThrows(IllegalArgumentException.class, () -> new Player(" ", start, 8));
        assertThrows(NullPointerException.class, () -> new Player("Explorer", null, 8));
        assertThrows(IllegalArgumentException.class, () -> new Player("Explorer", start, -1));

        Player player = new Player("Explorer", start, 8);
        assertThrows(NullPointerException.class, () -> player.canCarry(null));
        assertThrows(NullPointerException.class, () -> player.addItem(null));
    }

    @Test
    void eatingMagicCookieRemovesItAndPermanentlyIncreasesCapacity()
    {
        Player player = new Player("Explorer", start, 8);
        MagicCookie cookie = new MagicCookie();
        assertTrue(player.addItem(cookie));
        assertEquals(1, player.getTotalWeight());

        assertTrue(player.eat("cookie"));

        assertTrue(player.getInventory().isEmpty());
        assertNull(player.findItem("cookie"));
        assertEquals(13, player.getCarryingCapacity());
        assertEquals(13, player.getRemainingCapacity());
        assertEquals(0, player.getTotalWeight());
        assertFalse(player.eat("cookie"), "a cookie can only be eaten once");
    }

    @Test
    void ordinaryOrMissingItemsCannotBeEatenAndStateIsUnchanged()
    {
        Player player = new Player("Explorer", start, 8);
        player.addItem(map);

        assertFalse(player.eat("map"));
        assertFalse(player.eat("dragon"));
        assertFalse(player.eat(null));

        assertEquals(List.of(map), player.getInventory());
        assertEquals(8, player.getCarryingCapacity());
    }

    @Test
    void cookieCapacityGainAllowsCarryingMoreWeight()
    {
        Player player = new Player("Explorer", start, 8);
        player.addItem(map);
        player.addItem(monitor);
        assertTrue(player.addItem(new MagicCookie()));
        assertEquals(8, player.getTotalWeight());
        assertFalse(player.addItem(cable));

        assertTrue(player.eat("cookie"));
        assertTrue(player.addItem(cable));

        assertEquals(13, player.getCarryingCapacity());
        assertEquals(9, player.getTotalWeight());
        assertEquals(4, player.getRemainingCapacity());
    }
}
