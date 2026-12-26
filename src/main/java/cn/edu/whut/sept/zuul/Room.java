package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 表示游戏地图中的一个房间。
 *
 * <p>每个房间有唯一的一段描述，保存“方向名称 → 相邻房间”的出口映射，并可以存放任意数量的
 * {@link Item} 物品。房间负责生成自身的描述文本，因此出口和物品的显示细节不需要由
 * {@code Game} 类了解。出口使用 {@link LinkedHashMap}，保证显示顺序与设置顺序一致。</p>
 */
public class Room
{
    private final String description;
    private final Map<String, Room> exits;
    private final List<Item> items;

    /**
     * 创建一个初始没有任何出口和物品的房间。
     *
     * @param description 房间描述，例如 {@code in a lecture theater}，不能为空白
     * @throws IllegalArgumentException 当描述为 {@code null} 或空白字符串时抛出
     */
    public Room(String description)
    {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Room description must not be blank");
        }
        this.description = description;
        this.exits = new LinkedHashMap<>();
        this.items = new ArrayList<>();
    }

    /**
     * 设置一个方向上的出口；如果该方向已经存在出口，则用新房间替换。
     *
     * @param direction 出口方向名称，不能为空白
     * @param neighbor 沿该方向可以到达的房间，不能为 {@code null}
     * @throws IllegalArgumentException 当方向为 {@code null} 或空白字符串时抛出
     * @throws NullPointerException 当 {@code neighbor} 为 {@code null} 时抛出
     */
    public void setExit(String direction, Room neighbor)
    {
        if (direction == null || direction.isBlank()) {
            throw new IllegalArgumentException("Exit direction must not be blank");
        }
        Objects.requireNonNull(neighbor, "neighbor");
        exits.put(direction, neighbor);
    }

    /**
     * 返回不含出口和物品信息的房间短描述。
     *
     * @return 创建房间时传入的描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回完整的房间描述，依次包含房间位置、可用出口和地面上的物品。
     *
     * @return 房间长描述；没有物品时包含一行 {@code Items here: none}
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
    }

    /**
     * 拼接当前房间所有出口方向的文本表示。
     *
     * @return 以 {@code Exits:} 开头的出口列表；没有出口时为 {@code Exits: none}
     */
    private String getExitString()
    {
        if (exits.isEmpty()) {
            return "Exits: none";
        }
        StringBuilder text = new StringBuilder("Exits:");
        for (String direction : exits.keySet()) {
            text.append(' ').append(direction);
        }
        return text.toString();
    }

    /**
     * 生成当前房间地面物品的详细列表，每件物品包含名称、描述和重量。
     *
     * @return 以 {@code Items here:} 开头的多行文本；没有物品时为 {@code Items here: none}
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return "Items here: none";
        }
        StringBuilder text = new StringBuilder("Items here:");
        for (Item item : items) {
            text.append(System.lineSeparator()).append("  ").append(item.getDisplayText());
        }
        return text.toString();
    }

    /**
     * 查询指定方向上的相邻房间。
     *
     * @param direction 出口方向名称
     * @return 对应房间；该方向没有出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 在房间中增加一件物品。
     *
     * @param item 要放入房间的物品
     * @throws NullPointerException 当物品为 {@code null} 时抛出
     */
    public void addItem(Item item)
    {
        items.add(Objects.requireNonNull(item, "item"));
    }

    /**
     * 按名称查找房间中的第一件匹配物品，但不会将其移除。
     *
     * @param name 物品名称，允许为 {@code null}
     * @return 找到的物品；不存在时返回 {@code null}
     */
    public Item findItem(String name)
    {
        if (name == null) {
            return null;
        }
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称移除房间中的第一件匹配物品并将其返回。
     *
     * @param name 物品名称，允许为 {@code null}
     * @return 被移除的物品；不存在时返回 {@code null}
     */
    public Item removeItem(String name)
    {
        if (name == null) {
            return null;
        }
        for (int index = 0; index < items.size(); index++) {
            Item item = items.get(index);
            if (item.getName().equals(name)) {
                items.remove(index);
                return item;
            }
        }
        return null;
    }

    /**
     * 返回房间内物品的只读快照。
     *
     * @return 按放入顺序排列的不可修改物品列表
     */
    public List<Item> getItems()
    {
        return List.copyOf(items);
    }

    /**
     * 计算房间内所有物品的总重量。
     *
     * @return 物品重量之和，单位为千克；房间为空时返回 0
     */
    public int getTotalItemWeight()
    {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }
}
