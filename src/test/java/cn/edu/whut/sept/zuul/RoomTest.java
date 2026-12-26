package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 验证房间的出口顺序、物品容器和长描述生成。
 */
class RoomTest
{
    @Test
    void newRoomHasNoExitsAndNoItems()
    {
        Room room = new Room("in a quiet study");

        assertEquals("in a quiet study", room.getShortDescription());
        assertNull(room.getExit("north"));
        assertTrue(room.getItems().isEmpty());
        assertEquals(0, room.getTotalItemWeight());
        assertEquals("You are in a quiet study.\nExits: none\nItems here: none", room.getLongDescription());
    }

    @Test
    void exitsKeepInsertionOrderAndCanBeLookedUp()
    {
        Room hall = new Room("in a hall");
        Room lab = new Room("in a lab");
        Room office = new Room("in an office");
        Room room = new Room("at a junction");
        room.setExit("south", lab);
        room.setExit("north", hall);
        room.setExit("east", office);

        assertSame(lab, room.getExit("south"));
        assertSame(hall, room.getExit("north"));
        assertSame(office, room.getExit("east"));
        assertNull(room.getExit("west"));
        assertTrue(room.getLongDescription().contains("Exits: south north east\n"));
    }

    @Test
    void replacingAnExitKeepsTheOriginalDirectionPosition()
    {
        Room room = new Room("at a junction");
        Room first = new Room("in the first room");
        Room second = new Room("in the second room");
        room.setExit("north", first);
        room.setExit("south", new Room("in a side room"));
        room.setExit("north", second);

        assertSame(second, room.getExit("north"));
        assertTrue(room.getLongDescription().contains("Exits: north south\n"));
    }

    @Test
    void storesArbitraryItemsAndReportsTheirWeight()
    {
        Room room = new Room("in a lab");
        Item cable = new Item("cable", "a coiled network cable", 2);
        Item monitor = new Item("monitor", "a bulky CRT monitor", 6);
        room.addItem(cable);
        room.addItem(monitor);

        assertSame(cable, room.findItem("cable"));
        assertNull(room.findItem("missing"));
        assertNull(room.findItem(null));
        assertEquals(List.of(cable, monitor), room.getItems());
        assertEquals(8, room.getTotalItemWeight());
        assertTrue(room.getItemString().contains("cable - a coiled network cable (2 kg)"));
        assertTrue(room.getItemString().contains("monitor - a bulky CRT monitor (6 kg)"));
        assertTrue(room.getLongDescription().contains("Items here:"));
    }

    @Test
    void removesTheFirstItemWithMatchingName()
    {
        Room room = new Room("in a pantry");
        Item first = new Item("apple", "a red apple", 1);
        Item second = new Item("apple", "a green apple", 1);
        room.addItem(first);
        room.addItem(second);

        assertSame(first, room.removeItem("apple"));
        assertEquals(List.of(second), room.getItems());
        assertSame(second, room.removeItem("apple"));
        assertNull(room.removeItem("apple"));
        assertNull(room.removeItem(null));
    }

    @Test
    void itemListIsReadOnlySnapshot()
    {
        Room room = new Room("in a lab");
        room.addItem(new Item("cable", "a coiled network cable", 2));
        List<Item> items = room.getItems();

        assertThrows(UnsupportedOperationException.class,
                () -> items.add(new Item("plug", "a spare plug", 1)));
        room.addItem(new Item("plug", "a spare plug", 1));
        assertEquals(1, items.size(), "snapshot is not changed by later additions");
    }

    @Test
    void rejectsInvalidRoomAndItemArguments()
    {
        Room room = new Room("in a lab");

        assertThrows(IllegalArgumentException.class, () -> new Room(null));
        assertThrows(IllegalArgumentException.class, () -> new Room(" "));
        assertThrows(IllegalArgumentException.class, () -> room.setExit(" ", new Room("elsewhere")));
        assertThrows(NullPointerException.class, () -> room.setExit("north", null));
        assertThrows(NullPointerException.class, () -> room.addItem(null));
        assertTrue(room.getItems().isEmpty());
    }
}
