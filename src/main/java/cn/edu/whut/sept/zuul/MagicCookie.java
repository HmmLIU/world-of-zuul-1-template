package cn.edu.whut.sept.zuul;

/**
 * 魔法饼干：玩家吃掉后永久增加负重上限的特殊物品。
 *
 * <p>魔法饼干是一种 {@link Item}，可以被拾取、携带和放下，也可以在背包中被食用。
 * 负重加成是物品自身的属性，食用时由 {@link Player} 应用到玩家状态并移除该物品。</p>
 */
public class MagicCookie extends Item
{
    /** 默认魔法饼干提供的负重加成，单位为千克。 */
    public static final int DEFAULT_CAPACITY_BONUS = 5;

    private final int capacityBonus;

    /**
     * 创建具有指定加成值的魔法饼干。
     *
     * @param name 物品名称，不能为空白
     * @param description 物品描述，不能为空白
     * @param weight 物品重量，必须为正数
     * @param capacityBonus 食用后增加的负重上限，必须为正数
     * @throws IllegalArgumentException 当重量或负重加成不是正数时抛出
     */
    public MagicCookie(String name, String description, int weight, int capacityBonus)
    {
        super(name, description, weight);
        if (capacityBonus <= 0) {
            throw new IllegalArgumentException("Capacity bonus must be positive");
        }
        this.capacityBonus = capacityBonus;
    }

    /**
     * 创建游戏默认的魔法饼干：名称 {@code cookie}，重量 1 kg，负重加成 5 kg。
     */
    public MagicCookie()
    {
        this("cookie", "a magic cookie that smells of cinnamon", 1, DEFAULT_CAPACITY_BONUS);
    }

    /**
     * 返回食用后可以增加的负重上限。
     *
     * @return 正整数千克数
     */
    public int getCapacityBonus()
    {
        return capacityBonus;
    }
}
