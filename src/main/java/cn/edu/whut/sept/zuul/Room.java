package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏地图中的一个房间。
 *
 * <p>每个房间有唯一的一段描述，并保存“方向名称 → 相邻房间”的出口映射。
 * 房间负责生成自身的长描述，因此显示出口的细节不需要由 {@code Game} 类了解。</p>
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /**
     * 创建一个初始没有任何出口的房间。
     *
     * @param description 房间描述，例如 {@code in a lecture theater}
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置一个方向上的出口。
     *
     * @param direction 出口方向名称
     * @param neighbor 沿该方向可以到达的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回不含出口信息的房间短描述。
     *
     * @return 创建房间时传入的描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回房间长描述，包括房间描述和可用出口列表。
     *
     * @return 形如 {@code You are outside ... .\nExits: east south west} 的文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 拼接当前房间所有出口方向的文本表示。
     *
     * @return 以 {@code Exits:} 开头的出口列表
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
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
}

