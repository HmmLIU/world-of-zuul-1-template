package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.Objects;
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
    private final Parser parser;
    private final PrintStream out;
    private final CommandDispatcher dispatcher;
    private Room currentRoom;

    /**
     * 使用标准输入输出创建游戏，并初始化地图和解析器。
     */
    public Game()
    {
        this(new Scanner(System.in), System.out);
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
        this.out = Objects.requireNonNull(out, "out");
        createRooms();
        parser = new Parser(Objects.requireNonNull(input, "input"), out);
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
        dispatcher.register(CommandWord.HELP, this::printHelp);
        dispatcher.register(CommandWord.QUIT, this::quit);
    }

    /**
     * 创建所有房间对象并连接其出口，最后把玩家放到起点。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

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

        currentRoom = outside;  // start game outside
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
        out.println(currentRoom.getLongDescription());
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
        out.println(currentRoom.getLongDescription());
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
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            out.println("There is no door!");
        }
        else {
            currentRoom = nextRoom;
            out.println(currentRoom.getLongDescription());
        }
        return false;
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
