package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 表示玩家角色，保存玩家名称、当前位置、随身物品和负重上限。
 *
 * <p>{@code Player} 只负责与玩家自身状态有关的操作：移动到某个房间、尝试携带或放下物品、
 * 查询物品和重量。是否允许走出某个出口、输出什么提示由 {@code Game} 负责协调。</p>
 */
public class Player
{
    private final String name;
    private final List<Item> inventory;
    private Room currentRoom;
    private int carryingCapacity;

    /**
     * 创建位于指定起点的玩家。
     *
     * @param name 玩家名称，不能为空白
     * @param startingRoom 玩家初始所在房间，不能为 {@code null}
     * @param carryingCapacity 初始负重上限，单位为千克，不能为负数
     * @throws IllegalArgumentException 当名称为空白或负重上限为负数时抛出
     * @throws NullPointerException 当起点房间为 {@code null} 时抛出
     */
    public Player(String name, Room startingRoom, int carryingCapacity)
    {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        if (carryingCapacity < 0) {
            throw new IllegalArgumentException("Carrying capacity must not be negative");
        }
        this.name = name;
        this.currentRoom = Objects.requireNonNull(startingRoom, "startingRoom");
        this.carryingCapacity = carryingCapacity;
        this.inventory = new ArrayList<>();
    }

    /**
     * 返回玩家名称。
     *
     * @return 玩家名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回玩家当前所在房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 将玩家移动到指定房间。出口是否连通由调用者在调用前验证。
     *
     * @param nextRoom 玩家将要进入的房间，不能为 {@code null}
     * @throws NullPointerException 当目标房间为 {@code null} 时抛出
     */
    public void moveTo(Room nextRoom)
    {
        this.currentRoom = Objects.requireNonNull(nextRoom, "nextRoom");
    }

    /**
     * 返回玩家当前的负重上限。
     *
     * @return 负重上限，单位为千克
     */
    public int getCarryingCapacity()
    {
        return carryingCapacity;
    }

    /**
     * 计算玩家随身物品的总重量。
     *
     * @return 所有随身物品重量之和，单位为千克
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 计算玩家还能继续携带多少重量。
     *
     * @return 负重上限减去随身物品总重量
     */
    public int getRemainingCapacity()
    {
        return carryingCapacity - getTotalWeight();
    }

    /**
     * 判断玩家是否还能携带指定物品，不会改变玩家状态。
     *
     * @param item 待判断物品，不能为 {@code null}
     * @return 当前总重量加上该物品重量不超过负重上限时返回 {@code true}
     * @throws NullPointerException 当物品为 {@code null} 时抛出
     */
    public boolean canCarry(Item item)
    {
        Objects.requireNonNull(item, "item");
        return getTotalWeight() + item.getWeight() <= carryingCapacity;
    }

    /**
     * 尝试把物品放入背包。若会超过负重上限，则玩家状态保持不变。
     *
     * @param item 待携带的物品，不能为 {@code null}
     * @return 成功放入时返回 {@code true}，超重时返回 {@code false}
     * @throws NullPointerException 当物品为 {@code null} 时抛出
     */
    public boolean addItem(Item item)
    {
        if (!canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 按名称查找玩家背包中的第一件匹配物品。
     *
     * @param name 物品名称，允许为 {@code null}
     * @return 找到的物品；不存在时返回 {@code null}
     */
    public Item findItem(String name)
    {
        if (name == null) {
            return null;
        }
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称移除玩家背包中的第一件匹配物品。
     *
     * @param name 物品名称，允许为 {@code null}
     * @return 被移除的物品；不存在时返回 {@code null}
     */
    public Item removeItem(String name)
    {
        if (name == null) {
            return null;
        }
        for (int index = 0; index < inventory.size(); index++) {
            Item item = inventory.get(index);
            if (item.getName().equals(name)) {
                inventory.remove(index);
                return item;
            }
        }
        return null;
    }

    /**
     * 尝试吃掉背包中的魔法饼干。
     *
     * <p>只有背包中存在名称匹配的 {@link MagicCookie} 时才会成功。成功后移除该饼干，
     * 并把饼干的负重加成永久加入玩家的负重上限；普通物品不能被食用且状态不变。</p>
     *
     * @param itemName 要食用的物品名称
     * @return 成功吃掉魔法饼干时返回 {@code true}，否则返回 {@code false}
     */
    public boolean eat(String itemName)
    {
        Item item = findItem(itemName);
        if (!(item instanceof MagicCookie)) {
            return false;
        }
        MagicCookie cookie = (MagicCookie) item;
        inventory.remove(cookie);
        carryingCapacity += cookie.getCapacityBonus();
        return true;
    }

    /**
     * 返回背包中全部物品的只读快照。
     *
     * @return 按拾取顺序排列的不可修改物品列表
     */
    public List<Item> getInventory()
    {
        return List.copyOf(inventory);
    }
}
