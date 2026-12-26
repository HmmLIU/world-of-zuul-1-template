package cn.edu.whut.sept.zuul;

/**
 * 表示可以放在房间中或被玩家携带的物品。
 *
 * <p>物品是不可变的值对象：名称用于命令中的精确引用，描述用于在房间或背包列表中展示，
 * 重量以整数千克表示。名称和描述不能为空，重量必须为正数。</p>
 */
public class Item
{
    private final String name;
    private final String description;
    private final int weight;

    /**
     * 创建物品。
     *
     * @param name 物品的简短名称，例如 {@code map}，用于 {@code take}/{@code drop} 等命令
     * @param description 给玩家阅读的物品描述
     * @param weight 物品重量，单位为千克，必须大于 0
     * @throws IllegalArgumentException 当名称或描述为空白，或者重量不是正数时抛出
     */
    public Item(String name, String description, int weight)
    {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Item description must not be blank");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Item weight must be positive");
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 返回物品名称。
     *
     * @return 用于命令引用的简短名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物品的详细描述。
     *
     * @return 展示给玩家的描述文本
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物品重量。
     *
     * @return 以千克为单位的正整数重量
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回用于详细物品列表的一行展示文本，包含名称、描述和重量。
     *
     * @return 形如 {@code map - a folded campus map (1 kg)} 的文本
     */
    public String getDisplayText()
    {
        return name + " - " + description + " (" + weight + " kg)";
    }

    /**
     * 返回适合放入简要物品列表的文本表示。
     *
     * @return 形如 {@code map (1 kg)} 的文本
     */
    @Override
    public String toString()
    {
        return name + " (" + weight + " kg)";
    }
}
