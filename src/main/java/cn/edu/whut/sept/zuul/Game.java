package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;

/**
 * “World of Zuul”应用程序的主控类。
 *
 * <p>《World of Zuul》是一款简单的文本冒险游戏，用户可以在一些房间组成的迷宫中探险。
 * {@code Game} 实例负责创建并连接所有房间、组装解析器，并在 {@link #play()} 中执行
 * “读取命令—处理命令”的主循环。</p>
 *
 * <p>控制台输入和输出通过构造器注入，默认构造器使用标准输入输出；测试可以传入脚本化的
 * 输入和捕获的输出，从而在不修改全局标准流的情况下验证游戏行为。</p>
 *
 * <p>命令分派使用 {@link CommandDispatcher}：每个命令词在构造阶段注册一个处理方法，
 * {@link #processCommand(Command)} 只负责识别未知命令并转交分派器，新增命令无需修改该分派逻辑。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Game
{
    private static final String PLAYER_NAME = "Explorer";
    private static final int INITIAL_CARRYING_CAPACITY = 8;

    private final Parser parser;
    private final PrintStream out;
    private final CommandDispatcher dispatcher;
    private final Player player;
    private final Random random;
    private final List<Room> rooms;
    private final Deque<Room> roomHistory;

    /**
     * 使用标准输入输出创建游戏，并初始化地图和解析器。
     */
    public Game()
    {
        this(new Scanner(System.in), System.out, new Random());
    }

    /**
     * 使用指定的输入源和输出目标创建游戏。
     *
     * @param input 提供用户命令行的扫描器
     * @param out 接收游戏输出的目标流
     * @throws NullPointerException 当 {@code input} 或 {@code out} 为 {@code null} 时抛出
     */
    public Game(Scanner input, PrintStream out)
    {
        this(input, out, new Random());
    }

    /**
     * 使用指定的输入源、输出目标和随机源创建游戏。
     *
     * <p>随机源用于决定魔法饼干放在哪一个非起点房间；测试可注入确定性的随机源，
     * 使饼干位置和依赖它的断言可以重复。</p>
     *
     * @param input 提供用户命令行的扫描器
     * @param out 接收游戏输出的目标流
     * @param random 用于随机摆放魔法饼干的随机源
     * @throws NullPointerException 当任一参数为 {@code null} 时抛出
     */
    public Game(Scanner input, PrintStream out, Random random)
    {
        this.out = Objects.requireNonNull(out, "out");
        this.random = Objects.requireNonNull(random, "random");
        this.rooms = new ArrayList<>();
        this.roomHistory = new ArrayDeque<>();
        Room startingRoom = createRooms();
        parser = new Parser(Objects.requireNonNull(input, "input"), out);
        player = new Player(PLAYER_NAME, startingRoom, INITIAL_CARRYING_CAPACITY);
        dispatcher = new CommandDispatcher();
        registerCommandHandlers();
    }

    /**
     * 为每个可执行命令注册处理方法，建立命令词与游戏行为的绑定。
     */
    private void registerCommandHandlers()
    {
        dispatcher.register(CommandWord.GO, this::goRoom);
        dispatcher.register(CommandWord.LOOK, this::look);
        dispatcher.register(CommandWord.TAKE, this::take);
        dispatcher.register(CommandWord.DROP, this::drop);
        dispatcher.register(CommandWord.ITEMS, this::showItems);
        dispatcher.register(CommandWord.EAT, this::eat);
        dispatcher.register(CommandWord.BACK, this::goBack);
        dispatcher.register(CommandWord.HELP, this::printHelp);
        dispatcher.register(CommandWord.QUIT, this::quit);
    }

    /**
     * 创建所有房间对象、连接出口并放置物品。
     *
     * @return 玩家应当开始的房间 {@code outside}
     */
    private Room createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        rooms.add(outside);
        rooms.add(theater);
        rooms.add(pub);
        rooms.add(lab);
        rooms.add(office);

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        outside.addItem(new Item("map", "a folded campus map", 1));
        theater.addItem(new Item("script", "a dog-eared rehearsal script", 2));
        pub.addItem(new Item("mug", "a chipped ceramic mug", 3));
        lab.addItem(new Item("cable", "a coiled network cable", 2));
        lab.addItem(new Item("monitor", "a bulky CRT monitor", 6));
        office.addItem(new Item("ledger", "a heavy leather ledger", 7));
        office.addItem(new Item("stamp", "a brass office stamp", 1));

        int cookieRoomIndex = 1 + random.nextInt(rooms.size() - 1);
        rooms.get(cookieRoomIndex).addItem(new MagicCookie());

        return outside;
    }

    /**
     * 游戏主控循环：先打印欢迎信息，再反复读取并执行命令，直到用户输入退出命令。
     */
    public void play()
    {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息和当前房间的描述。
     */
    private void printWelcome()
    {
        out.println();
        out.println("Welcome to the World of Zuul!");
        out.println("World of Zuul is a new, incredibly boring adventure game.");
        out.println("Type 'help' if you need help.");
        out.println();
        out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令。
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成
     * @return 如果执行的是游戏结束指令，则返回 {@code true}，否则返回 {@code false}
     */
    private boolean processCommand(Command command)
    {
        if (command.isUnknown()) {
            out.println("I don't know what you mean...");
            return false;
        }
        return dispatcher.dispatch(command);
    }

    /**
     * 执行 help 指令，输出欢迎性的说明和当前支持的全部命令。
     *
     * @param command 已识别的 help 命令，附加参数会被忽略
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean printHelp(Command command)
    {
        out.println("You are lost. You are alone. You wander");
        out.println("around at the university.");
        out.println();
        out.println("Your command words are:");
        out.println(parser.getCommandList());
        return false;
    }

    /**
     * 执行 look 指令，输出当前房间的位置、出口和地面物品的完整描述。
     *
     * @param command 已识别的 look 命令，附加参数会被忽略
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean look(Command command)
    {
        out.println(player.getCurrentRoom().getLongDescription());
        return false;
    }

    /**
     * 执行 go 指令：沿指定方向的出口移动到相邻房间。
     *
     * <p>缺少方向时提示 {@code Go where?}；出口不存在时提示 {@code There is no door!}；
     * 移动成功时输出新房间的长描述。</p>
     *
     * @param command 包含方向和可能多余参数的 go 命令
     * @return 始终返回 {@code false}，移动不会直接结束游戏
     */
    private boolean goRoom(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            out.println("There is no door!");
        }
        else {
            roomHistory.push(player.getCurrentRoom());
            player.moveTo(nextRoom);
            out.println(player.getCurrentRoom().getLongDescription());
        }
        return false;
    }

    /**
     * 执行 back 指令：沿移动历史返回上一个房间。
     *
     * <p>只有成功的移动才会把出发房间压入历史栈；返回操作弹出栈顶房间，不会把当前房间再次压栈，
     * 因此连续执行 back 可以逐层回到起点。已经位于起点且历史为空时只输出提示。</p>
     *
     * @param command 不带参数的 back 命令
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean goBack(Command command)
    {
        if (command.hasSecondWord()) {
            out.println("Back where?");
            return false;
        }
        if (roomHistory.isEmpty()) {
            out.println("You are at the starting point. There is no way back.");
            return false;
        }
        Room previousRoom = roomHistory.pop();
        player.moveTo(previousRoom);
        out.println(player.getCurrentRoom().getLongDescription());
        return false;
    }

    /**
     * 执行 take 指令：从当前房间拾取一件物品并放入背包。
     *
     * <p>物品不存在、缺少物品名称或超过负重上限时只输出提示，不改变房间和背包。
     * 只有成功放入背包后，物品才从房间地面移除。</p>
     *
     * @param command 包含物品名称的 take 命令
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean take(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Take what?");
            return false;
        }
        String itemName = command.getSecondWord();
        Room room = player.getCurrentRoom();
        Item item = room.findItem(itemName);
        if (item == null) {
            out.println("There is no " + itemName + " here.");
            return false;
        }
        if (!player.addItem(item)) {
            out.println("You cannot carry the " + itemName + ": it is too heavy.");
            out.println("You are carrying " + player.getTotalWeight()
                    + " kg of a possible " + player.getCarryingCapacity() + " kg.");
            return false;
        }
        room.removeItem(itemName);
        out.println("You take the " + itemName + " (" + item.getWeight() + " kg).");
        out.println("Carried weight: " + player.getTotalWeight() + "/"
                + player.getCarryingCapacity() + " kg.");
        return false;
    }

    /**
     * 执行 drop 指令：把指定物品从背包放回当前房间；参数为 {@code all} 时放下全部物品。
     *
     * @param command 包含物品名称或 {@code all} 的 drop 命令
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean drop(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Drop what?");
            return false;
        }
        String itemName = command.getSecondWord();
        if ("all".equals(itemName)) {
            return dropAll();
        }
        Item item = player.removeItem(itemName);
        if (item == null) {
            out.println("You are not carrying the " + itemName + ".");
            return false;
        }
        player.getCurrentRoom().addItem(item);
        out.println("You drop the " + itemName + " (" + item.getWeight() + " kg).");
        return false;
    }

    /**
     * 把背包中的所有物品放回当前房间并报告放下的总重量。
     *
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean dropAll()
    {
        List<Item> carried = player.getInventory();
        if (carried.isEmpty()) {
            out.println("You are not carrying anything.");
            return false;
        }
        int totalWeight = player.getTotalWeight();
        for (Item item : carried) {
            player.removeItem(item.getName());
            player.getCurrentRoom().addItem(item);
        }
        out.println("You drop all your items (" + totalWeight + " kg).");
        return false;
    }

    /**
     * 执行 items 指令：详细列出当前房间的物品及总重量，以及玩家随身物品、总重量和负重上限。
     *
     * @param command 已识别的 items 命令，附加参数会被忽略
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean showItems(Command command)
    {
        Room room = player.getCurrentRoom();
        out.println("Items in this room:");
        printItemLines(room.getItems());
        out.println("Room items total weight: " + room.getTotalItemWeight() + " kg");
        out.println();
        out.println("Items you are carrying:");
        printItemLines(player.getInventory());
        out.println("Carried weight: " + player.getTotalWeight()
                + " kg (capacity: " + player.getCarryingCapacity() + " kg)");
        return false;
    }

    /**
     * 执行 eat 指令：吃掉背包中的魔法饼干并增加负重上限。
     *
     * @param command 包含物品名称的 eat 命令，目前仅魔法饼干可以食用
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean eat(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Eat what?");
            return false;
        }
        String itemName = command.getSecondWord();
        if (player.findItem(itemName) == null) {
            out.println("You are not carrying the " + itemName + ".");
            return false;
        }
        int oldCapacity = player.getCarryingCapacity();
        if (!player.eat(itemName)) {
            out.println("You cannot eat the " + itemName + ".");
            return false;
        }
        int gained = player.getCarryingCapacity() - oldCapacity;
        out.println("You eat the magic cookie. Your carrying capacity increases by "
                + gained + " kg to " + player.getCarryingCapacity() + " kg.");
        out.println("Carried weight: " + player.getTotalWeight()
                + " kg (capacity: " + player.getCarryingCapacity() + " kg).");
        return false;
    }

    /**
     * 按详细格式输出一个物品列表；列表为空时输出 {@code none}。
     *
     * @param items 要输出的物品列表
     */
    private void printItemLines(List<Item> items)
    {
        if (items.isEmpty()) {
            out.println("  none");
            return;
        }
        for (Item item : items) {
            out.println("  " + item.getDisplayText());
        }
    }

    /**
     * 返回玩家对象，供同包测试观察位置、背包和负重状态。
     *
     * @return 当前游戏会话的玩家
     */
    Player getPlayer()
    {
        return player;
    }

    /**
     * 返回所有房间的只读快照，顺序为起点、报告厅、酒吧、实验室、办公室。
     *
     * @return 不可修改的房间列表
     */
    List<Room> getRooms()
    {
        return List.copyOf(rooms);
    }

    /**
     * 执行 quit 指令。若用户还输入了其他参数，则提示 {@code Quit what?} 并继续游戏。
     *
     * @param command 待处理的 quit 命令
     * @return 命令没有多余参数、游戏应当结束时返回 {@code true}，否则返回 {@code false}
     */
    private boolean quit(Command command)
    {
        if (command.hasSecondWord()) {
            out.println("Quit what?");
            return false;
        }
        return true;
    }
}
