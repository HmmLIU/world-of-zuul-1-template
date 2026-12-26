# World of Zuul 课程实践报告

> 课程：软件工程实践一　|　作者：HmmLIU　|　日期：2026-12-26
>
> 个人仓库：<https://github.com/HmmLIU/world-of-zuul-1-template>

## 摘要

本实践在个人 Fork 仓库中完成了 World of Zuul 文本探险游戏的工程化改进。工作从阅读模板源码开始，先引入 Maven 和 JUnit 5 并建立 8 个基线特征测试，再依次完成控制台输入输出注入、命令分派重构、房间物品与 `look`、`Player` 与背包负重（`take` / `drop` / `items`）、魔法饼干与 `eat`、导航历史与 `back` 等功能。最终工程包含 12 个 Java 类型、13 个测试类，共 77 个测试全部通过，并已在个人 GitHub 仓库中形成 12 次开发提交和后续文档定稿提交。本报告记录结构分析、设计取舍、实现说明、测试结果和过程反思。

## 1. 任务与范围

任务通知要求：在个人账号下 Fork 模板仓库，所有开发均在个人仓库中进行，及时同步本地与远程，并在腾讯文档表单中登记仓库地址。评分依据是 GitHub 线上仓库中的开发内容与过程痕迹，因此只提交最终代码是不够的。

模板 `README.md` 进一步给出具体成果：

1. 描述样例工程结构，并用 UML 图说明类及其关系；
2. 按照 Javadoc 规范标注包、类、方法、参数、返回值和关键语句，统一编码规范；
3. 分析样例的设计缺陷，改进 `Game.processCommand()` 的 `if/else` 命令分派，并实现、测试；
4. 完成约 3 项功能扩充；
5. 编写可重复执行的单元测试；
6. 在仓库根目录提交本报告 `REPORT.md`。

附件《类的设计》（第 7 章，书页 149–180）是设计理论来源，包含练习 7-1 至 7-56，并不要求全部实现。本实践选用其中与模板任务直接相关的主线：代码重复与封装、耦合与内聚、责任驱动设计、先建立基线测试再重构、命令词枚举化、将职责交给数据的所有者，以及用对象状态而非不断增长的条件链处理命令。

实际交付的扩充为四项：**房间物品与 `look`、玩家与背包负重、魔法饼干与 `eat`、可逐层回退的 `back`**。其中魔法饼干建立在物品和背包之上，`back` 结合玩家位置实现，四项功能相互衔接。

## 2. 基线工程结构分析

### 2.1 代码组成

模板是纯 Java 控制台程序，源文件原本位于 `src/cn/edu/whut/sept/zuul`，包名为 `cn.edu.whut.sept.zuul`。基线包含 6 个类、约 300 行代码，没有构建文件和测试。

| 类 | 基线职责 | 关键成员 |
|---|---|---|
| `Main` | 程序入口 | 创建 `Game` 并调用 `play()` |
| `Game` | 流程控制；组装房间和解析器 | `parser`、`currentRoom`、`play()`、`processCommand()`、`goRoom()`、`quit()` |
| `Parser` | 从 `System.in` 读取一行并切分前两个单词 | `commands`、`reader`、`getCommand()`、`showCommands()` |
| `CommandWords` | 保存合法命令词并打印命令列表 | `validCommands = {go, quit, help}` |
| `Command` | 保存一次命令解析结果 | `commandWord`、`secondWord`、`isUnknown()`、`hasSecondWord()` |
| `Room` | 保存描述和方向到相邻房间的映射 | `description`、`exits`、`setExit()`、`getExit()`、`getLongDescription()` |

### 2.2 基线类图

```mermaid
classDiagram
    class Main
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play()
        -createRooms()
        -printWelcome()
        -processCommand(Command) boolean
        -printHelp()
        -goRoom(Command)
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        +Room(String)
        +setExit(String, Room)
        +getExit(String) Room
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 组合
    Game o-- Room : currentRoom
    Game ..> Command : 使用
    Parser *-- CommandWords : 组合
    Parser ..> Command : 创建
    Room o-- Room : 出口指向相邻房间
```

### 2.3 基线运行逻辑与地图

`Main` 创建 `Game`；`Game` 构造时创建 5 个房间并连接双向出口，再创建 `Parser`。`play()` 打印欢迎语和当前房间长描述，随后循环读取并处理命令，直到不带参数的 `quit` 结束。

```text
                     lecture theater
                            |
                         west|east
                            |
campus pub ---- east|west - outside - south|north ---- computing lab ---- east|west ---- computing admin office
```

| 基线命令 | 行为 |
|---|---|
| `go <direction>` | 沿当前房间出口移动，成功时打印新房间长描述；缺方向提示 `Go where?`；无出口提示 `There is no door!` |
| `help` | 打印说明文字和合法命令词 |
| `quit` | 无参数时结束；带参数时提示 `Quit what?` 并继续 |
| 其他首词 | 提示 `I don't know what you mean...` 并继续 |

`Parser` 只保留输入行的前两个单词，其后的内容被忽略。`Command` 使用 `null` 命令词表示未知命令。

### 2.4 基线已有的优点

- `Room` 已用 `HashMap<String, Room>` 保存出口，具备按任意方向扩展的基本结构，而不是为每个方向声明一个字段。
- `Room.getLongDescription()` 集中生成房间长描述，`Game` 无需重复拼接出口文本，体现了基本的信息专家原则。
- `Game` 的中文 Javadoc 较完整，为后续标注提供了风格样例。
- 类数量少、职责边界总体清晰，适合作为小步重构的起点。

### 2.5 基线问题清单与解决情况

| 编号 | 基线现象 | 影响 | 最终解决方式 |
|---|---|---|---|
| D1 | `Game.processCommand()` 使用字符串比较的 `if/else` 链 | 每加一条命令都要修改同一方法，方法持续膨胀 | `CommandWord` 枚举 + `CommandHandler` + `CommandDispatcher` 注册表 |
| D2 | 帮助列表由 `CommandWords.showAll()` 直接打印，新增命令容易漏改帮助 | 隐性耦合，需要人工同步 | 帮助文本来自 `CommandWord` 枚举，经 `CommandWords.getCommandList()` 返回文本，由 `Game` 输出 |
| D3 | `Game`、`Parser` 固定使用 `System.in` / `System.out` | 无法脚本化测试、超重和随机行为难复现 | 构造器注入 `Scanner`、`PrintStream`，`Game` 另可注入 `Random` |
| D4 | 除 `Game` 外缺少类、方法和参数说明 | 可读性、可维护性不足 | 补齐包、类、枚举、接口、方法和参数的 Javadoc |
| D5 | 出口来自 `HashMap.keySet()` | 出口显示顺序不确定，输出测试不稳定 | `Room` 改用 `LinkedHashMap`，保持设置顺序 |
| D6 | 没有构建配置、测试；输入结束时抛出异常 | 无法自动验证；管道输入可能崩溃 | Maven + JUnit 5；`Parser` 将输入耗尽视为 `quit` |
| D7 | 所有可变状态都在 `Game`，没有玩家和物品实体 | 无法表达位置、负重等职责 | 引入 `Item`、`MagicCookie`、`Player`，将位置和背包交给 `Player`，`Game` 只协调流程 |
| D8 | 字符串命令词拼写错误只能运行时发现 | 命令扩展易出错 | `Command` 的命令词改为枚举类型 `CommandWord`，由编译器检查 |

## 3. 设计改进与重构

### 3.1 工程化基础

- 采用 **Maven 标准目录布局**：主代码位于 `src/main/java`，测试位于 `src/test/java`；`pom.xml` 指定 UTF-8 编码和 Java 17 编译级别，引入 JUnit Jupiter 5.10.3，使用 Maven Surefire 3.5.4。
- 新增 `.editorconfig`，统一 UTF-8、LF、4 空格 Java 缩进、去除行尾空白；扩展 `.gitignore` 忽略 `target/`、IDE 文件和日志。
- 新增 GitHub Actions 工作流 `.github/workflows/maven-tests.yml`：每次向 `master` 推送或提交 PR 时，在 JDK 17 上执行 `mvn -B -ntp verify`。模板自带的 `linter.yml` 保留作参考。
- 原有 `README.md` 的任务要求保持原文，仅在末尾追加项目运行说明。

### 3.2 从字符串分支到枚举分派器

**问题。** 基线 `processCommand()` 中的 `commandWord.equals("help")` 等分支既承担查找又承担执行，帮助列表另存一份字符串数组。新增命令要同时改枚举语义、分派分支、命令词表和帮助文本，漏改时编译器不会报错。

**实现。** 引入三个协作角色：

- `CommandWord`：强类型命令词枚举。当前包括 `GO`、`LOOK`、`TAKE`、`DROP`、`ITEMS`、`EAT`、`BACK`、`HELP`、`QUIT` 和不可执行的 `UNKNOWN`。每个可执行常量同时保存控制台关键字和帮助文本。
- `CommandHandler`：函数式接口，唯一方法 `boolean execute(Command command)`；返回 `true` 表示本次命令结束后游戏退出。它把“做什么”与“何时分派”分离。
- `CommandDispatcher`：内部使用 `EnumMap<CommandWord, CommandHandler>` 保存处理器，`register()` 注册、`dispatch()` 按命令词查找并执行，`supports()` 查询注册状态；拒绝注册 `UNKNOWN`、重复注册、分派未知命令以及分派未注册处理器。

`Game` 在构造时通过方法引用登记处理器：

```java
dispatcher.register(CommandWord.GO, this::goRoom);
dispatcher.register(CommandWord.LOOK, this::look);
dispatcher.register(CommandWord.TAKE, this::take);
// ... DROP、ITEMS、EAT、BACK、HELP、QUIT

private boolean processCommand(Command command)
{
    if (command.isUnknown()) {
        out.println("I don't know what you mean...");
        return false;
    }
    return dispatcher.dispatch(command);
}
```

新增命令只需：在枚举中声明关键字和帮助文本，编写处理器方法，在 `registerCommandHandlers()` 中登记一行；`processCommand()` 和帮助输出逻辑都不需要修改。帮助列表直接遍历枚举生成，消除了模板中帮助文字与实际命令表之间的重复。

`CommandWords` 的职责因此收敛为：构造“关键字符串 → `CommandWord`”的只读映射、识别合法词、生成帮助文本；它不再直接打印到 `System.out`。`Parser` 把命令词转换为枚举，`Command` 持有 `CommandWord` 和可选的第二个单词。

### 3.3 注入控制台输入输出与随机源

**问题。** 基线只能在测试中修改全局 `System.in`、`System.out`；随机物品位置若使用隐式 `new Random()`，测试会随运行变化而失败。

**实现。**

- `Parser` 提供 `Parser()`（标准流）和 `Parser(Scanner reader, PrintStream out)`；输入提示输出到注入流，并在读取前刷新。
- `Game` 提供 `Game()`、`Game(Scanner input, PrintStream out)` 和 `Game(Scanner input, PrintStream out, Random random)`。前两者分别委托给标准流和默认随机源。
- 生产入口 `Main` 仍只调用 `new Game().play()`。
- `Parser` 遇到输入耗尽时返回 `quit` 命令，使脚本化输入和管道输入都能正常结束并输出告别信息，而不是抛出 `NoSuchElementException`。
- `Game` 增加同包可见的 `getPlayer()`、`getRooms()` 只读观察入口，供测试断言状态；不向界面代码暴露可变内部集合。

测试中使用 `Scanner("脚本化命令")`、`ByteArrayOutputStream` 和 `FixedRandom` 构造确定性的游戏会话；而基线特征测试仍通过重定向标准流验证原始入口，二者互不替代。

### 3.4 责任驱动与领域模型

- `Item` 拥有名称、描述、重量；名称和描述不可为空白，重量必须为正数。`getDisplayText()` 负责单件物品的详细展示，`toString()` 负责简要展示。
- `Room` 拥有出口并管理地面物品，负责生成包含出口和全部地面物品的完整描述。出口使用 `LinkedHashMap` 保持插入顺序。
- `Player` 拥有姓名、当前房间、背包物品列表和负重上限。它对外提供 `moveTo`、`canCarry`、`addItem`、`removeItem`、`eat`、总重量、剩余容量和只读背包快照。超重时 `addItem` 返回 `false` 且不改变状态；`take` 仅在成功加入背包后才从房间移除物品。
- `Game` 不再保存 `currentRoom` 字段，而是协调 `Player`、`Parser`、`PrintStream`、命令分派器和导航历史栈。`Game` 决定提示文本，领域对象维护自身状态。
- `MagicCookie` 继承 `Item` 并增加只读 `capacityBonus`；`Player.eat` 应用加成并移除饼干，避免把“魔法饼干能做什么”硬编码进 `Item`。
- `back` 历史使用 `ArrayDeque<Room>` 作为栈：只有成功移动才压入出发房间，`back` 弹出栈顶并移动，不压入当前位置，因此可以逐层回退；失败移动、被拒绝的 `back xxx` 不改变历史。

### 3.5 最终类图

```mermaid
classDiagram
    class Main
    class Game {
        -Parser parser
        -PrintStream out
        -CommandDispatcher dispatcher
        -Player player
        -Random random
        -List~Room~ rooms
        -Deque~Room~ roomHistory
        +Game()
        +Game(Scanner, PrintStream)
        +Game(Scanner, PrintStream, Random)
        +play() void
        -processCommand(Command) boolean
        -registerCommandHandlers() void
        -createRooms() Room
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        -PrintStream out
        +Parser()
        +Parser(Scanner, PrintStream)
        +getCommand() Command
        +getCommandList() String
    }
    class CommandWords {
        -Map~String,CommandWord~ validCommands
        +CommandWords()
        +getCommandWord(String) CommandWord
        +isCommand(String) boolean
        +getCommandList() String
    }
    class CommandWord {
        <<enumeration>>
        GO
        LOOK
        TAKE
        DROP
        ITEMS
        EAT
        BACK
        HELP
        QUIT
        UNKNOWN
        -String word
        -String helpText
        +getWord() String
        +getHelpText() String
        +isUnknown() boolean
    }
    class Command {
        -CommandWord commandWord
        -String secondWord
        +getCommandWord() CommandWord
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class CommandHandler {
        <<interface>>
        +execute(Command) boolean
    }
    class CommandDispatcher {
        -Map~CommandWord,CommandHandler~ handlers
        +register(CommandWord, CommandHandler) void
        +dispatch(Command) boolean
        +supports(CommandWord) boolean
    }
    class Player {
        -String name
        -Room currentRoom
        -List~Item~ inventory
        -int carryingCapacity
        +getName() String
        +getCurrentRoom() Room
        +moveTo(Room) void
        +getTotalWeight() int
        +getRemainingCapacity() int
        +canCarry(Item) boolean
        +addItem(Item) boolean
        +removeItem(String) Item
        +eat(String) boolean
        +getInventory() List~Item~
    }
    class Room {
        -String description
        -Map~String,Room~ exits
        -List~Item~ items
        +setExit(String, Room) void
        +getExit(String) Room
        +getShortDescription() String
        +getLongDescription() String
        +getItemString() String
        +addItem(Item) void
        +findItem(String) Item
        +removeItem(String) Item
        +getItems() List~Item~
        +getTotalItemWeight() int
    }
    class Item {
        -String name
        -String description
        -int weight
        +getName() String
        +getDescription() String
        +getWeight() int
        +getDisplayText() String
    }
    class MagicCookie {
        +DEFAULT_CAPACITY_BONUS int
        -int capacityBonus
        +MagicCookie()
        +getCapacityBonus() int
    }

    Main ..> Game : 创建并启动
    Game *-- Parser : 组合
    Game *-- CommandDispatcher : 组合
    Game *-- Player : 拥有
    Game o-- Room : rooms / roomHistory
    Game ..> Command : 处理
    Game ..> Random : 随机摆放
    Parser *-- CommandWords : 组合
    Parser ..> Command : 创建
    CommandWords ..> CommandWord : 查找 / 生成帮助
    Command ..> CommandWord : 强类型命令词
    CommandDispatcher o-- CommandHandler : 保存处理器
    CommandHandler ..> Command : 执行
    Player o-- Room : currentRoom
    Player o-- Item : inventory
    Room o-- Room : exits 指向相邻房间
    Room o-- Item : items
    MagicCookie --|> Item : 继承
```

## 4. 功能扩充说明

### 4.1 房间物品与 `look`

**目标：** 每个房间可存放任意数量的物品，每件物品有名称、描述和重量；进入房间或执行 `look` 时显示当前房间信息及所有物品信息。

**实现要点：**

- `Item` 为不可变值对象，构造时校验名称/描述非空白、重量为正整数；`Item.getDisplayText()` 输出 `名称 - 描述 (重量 kg)`。
- `Room` 使用 `ArrayList<Item>` 保存地面物品，`addItem`/`findItem`/`removeItem`/`getItems`/`getTotalItemWeight` 分别负责添加、查找、移除、只读快照和总重量。`getLongDescription()` 在原有描述和出口信息后追加 `getItemString()`；空列表显示 `Items here: none`。
- 新增 `look` 命令处理器，只读输出当前房间长描述，不改变任何状态；欢迎语、移动进入新房间时也输出相同长描述，因此玩家不会错过地面物品。
- 地图中的固定物品：

| 房间 | 初始物品（名称：描述，重量） |
|---|---|
| outside | `map`：a folded campus map，1 kg |
| lecture theater | `script`：a dog-eared rehearsal script，2 kg |
| campus pub | `mug`：a chipped ceramic mug，3 kg |
| computing lab | `cable`：a coiled network cable，2 kg；`monitor`：a bulky CRT monitor，6 kg |
| computing admin office | `ledger`：a heavy leather ledger，7 kg；`stamp`：a brass office stamp，1 kg |

另外每个游戏会话随机在上述四个非起点房间之一放入一块魔法饼干，见 4.3。

### 4.2 `Player` 与背包负重：`take`、`drop`、`items`

**目标：** 独立的 `Player` 保存玩家姓名、当前房间、随身任意数量的物品和负重上限；玩家可以拾取、放下指定物品或全部物品，超重时得到提示；`items` 列出房间与随身物品及总重量。

**规则与实现：**

- 初始负重上限为 **8 kg**，玩家名为 `Explorer`，起点为 `outside`。`Player.addItem` 先通过 `canCarry` 判断 `当前总重量 + 物品重量 <= 上限`；等于上限允许，超出则返回 `false` 且背包不变。
- `goRoom` 通过 `player.getCurrentRoom().getExit(direction)` 查出口，成功后 `player.moveTo(nextRoom)`；移动、拾取、放下、查看都是不同处理器，各自只做一件事。
- `take ITEM`：缺少参数提示 `Take what?`；当前房间无此物品提示 `There is no ITEM here.`；超重提示 `You cannot carry the ITEM: it is too heavy.` 并显示当前负重/上限，房间和背包均不改变；成功时从房间移除物品、加入背包，并显示本件重量和累计负重。
- `drop ITEM`：从背包移除第一件同名物品并放回当前房间；未携带时提示 `You are not carrying the ITEM.`；`drop all` 把全部物品放回当前房间并报告放下的总重量，空背包时提示 `You are not carrying anything.`。
- `items`：先输出 `Items in this room:`、每件地面物品的详细展示行和 `Room items total weight: N kg`；再输出 `Items you are carrying:`、每件随身物品的详细展示行和 `Carried weight: N kg (capacity: M kg)`。没有物品时对应小节输出 `none`。
- `Player.getInventory()` 返回 `List.copyOf` 生成的只读快照；`Room.getItems()` 同样返回快照，外部不能通过返回列表修改内部状态。
- 权重设计使边界可以实际体验：`map(1) + monitor(6) = 7 kg`，再拾取 `cable(2)` 会达到 9 kg 而失败；`map + monitor + stamp = 8 kg` 恰好允许。

### 4.3 魔法饼干与 `eat cookie`

**目标：** 在随机房间放置魔法饼干；玩家找到并吃掉后永久提升负重上限。

**实现要点：**

- `MagicCookie` 继承 `Item`，默认名称为 `cookie`、描述为 `a magic cookie that smells of cinnamon`、重量 1 kg、负重加成为 **5 kg**（`MagicCookie.DEFAULT_CAPACITY_BONUS`）。构造器允许自定义名称、描述、重量和正数加成，并校验加成必须为正值。
- `Game` 构造时只在 **非起点房间**（报告厅、酒吧、实验室、办公室）中随机选择一个房间放入一块饼干，随机源通过 `Game(..., Random random)` 注入。生产环境使用 `new Random()`，因此每次启动位置不同；测试注入 `FixedRandom` 使位置固定。
- `eat COOKIE`：缺少参数提示 `Eat what?`；背包中没有该物品提示 `You are not carrying the XX.`；物品存在但不是 `MagicCookie` 时提示 `You cannot eat the XX.`；成功时移除饼干并增加 5 kg 上限，输出新上限及当前负重。
- 食用前饼干的 1 kg 也计入随身重量，食用后移除并增加上限。初始状态 8 kg，吃掉后变为 13 kg，例如可以同时携带 `monitor(6) + cable(2)`（原本加上持有饼干的重量会超过 8 kg）。饼干只能被消耗一次。

### 4.4 可逐层回退的 `back`

**目标：** 输入 `back` 回到上一个到过的房间，重复执行可沿历史回到起点，并正确处理无历史、带多余参数、失败移动等情况。

**实现要点：**

- `Game` 使用 `ArrayDeque<Room>` 作为导航历史栈。每次 `go` 成功时，先把出发房间 `push` 入栈，再把玩家移动到目标房间；移动失败、方向缺失不记录历史。
- `back` 无参数时：历史非空则 `pop` 出上一个房间、移动并输出该房间完整描述；历史为空则输出 `You are at the starting point. There is no way back.` 并保持当前位置。
- `back` 成功后不会把当前房间压栈，所以连续 `back` 可以逐层回到起点；在回到某一房间后再次正常 `go`，会按新的移动继续记录历史。
- 带多余参数的 `back xxx` 被拒绝并提示 `Back where?`，且不消耗历史；随后仍可正常 `back`。该行为避免用户误输入时丢失回退机会。

### 4.5 最终命令一览

| 命令 | 参数 | 作用 |
|---|---|---|
| `go DIRECTION` | 方向名 | 沿出口移动；成功则记录历史并显示新房间 |
| `look` | 无 | 查看当前房间描述、出口和地面物品 |
| `take ITEM` | 物品名 | 尝试拾取当前房间物品，检查负重 |
| `drop ITEM` | 物品名 | 放下背包中的一件物品 |
| `drop all` | `all` | 放下背包中的全部物品 |
| `items` | 无 | 列出房间物品及总重量、随身物品及总重量与负重上限 |
| `eat cookie` | 目前仅魔法饼干可食用 | 吃掉背包中的魔法饼干并增加负重上限 |
| `back` | 无 | 返回导航历史中的上一个房间，可重复逐层回退 |
| `help` | 无 | 显示由枚举自动生成的帮助列表 |
| `quit` | 无 | 结束游戏；带多余参数时提示 `Quit what?` 并继续 |

`help` 输出示例（来自实际运行）：

```text
Your command words are:
go DIRECTION - move through an exit to an adjacent room
look - describe the current room and list its items
take ITEM - pick up an item from the current room
drop ITEM / drop all - put down a carried item or everything
items - list room items and carried items with total weights
eat cookie - eat a magic cookie to increase carrying capacity
back - return to the previous room
help - show this help text
quit - end the game
```

## 5. 测试与质量验证

### 5.1 测试策略

1. **基线特征测试先行。** 在改动控制台行为之前编写 `GameCharacterizationTest`（8 个测试），通过重定向标准流固定原游戏的欢迎、移动、帮助、非法命令和退出行为。之后每次重构要求这些测试在不改断言的情况下继续通过。
2. **单元测试与集成测试结合。** `ItemTest`、`RoomTest`、`PlayerTest`、`MagicCookieTest`、`CommandWordsTest`、`CommandDispatcherTest`、`ParserTest` 直接验证领域对象和协作单元；`Game*Test` 使用注入的脚本化输入执行完整会话，验证玩家可见输出和状态变化。
3. **确定性。** `FixedRandom` 固定饼干所在房间；`Game(Scanner, PrintStream, Random)` 使依赖随机位置的测试可重复。对拥有多个同名物品的容器测试“移除第一件同名物品”，对只读快照测试后续增删不影响已取得快照。
4. **边界和反向测试。** 覆盖负重量、空重量、空白名称、超重、恰好等于上限、未携带物品、不能食用的普通物品、无历史 `back`、失败移动不记历史、`back` 带参数、饼干只能吃一次、重复 `back` 回起点等。

### 5.2 测试类与结果

| 测试类 | 用例数 | 主要关注点 |
|---|---:|---|
| `CommandDispatcherTest` | 5 | 注册、分派、返回值传递、重复/未知注册、缺失处理器 |
| `CommandWordsTest` | 3 | 每个枚举均可识别、未知词、帮助文本顺序和完整数量 |
| `GameBackTest` | 7 | 单步与多步回退、无历史提示、失败移动、带参数拒绝、重新前进 |
| `GameCharacterizationTest` | 8 | 基线控制台行为回归（保持断言不变） |
| `GameCookieTest` | 6 | 随机位置范围与唯一性、房间显示、吃掉后容量变化、不可食用/未携带提示 |
| `GameInventoryTest` | 8 | `take`/`drop`/`items` 端到端输出、超重拒绝、恰好满载、`drop all` |
| `GameIoTest` | 2 | 构造器注入输入输出、脚本输入耗尽时优雅退出 |
| `GameItemTest` | 4 | 初始物品显示、移动后显示、`look` 重复查看、帮助含 `look` |
| `ItemTest` | 4 | 属性读取、展示格式、空白名称/描述和非法重量校验 |
| `MagicCookieTest` | 3 | 默认属性、自定义加成、非正加成拒绝 |
| `ParserTest` | 8 | 切词、仅取前两词、空行/未知词、大小写、帮助文本、输入结束返回 `quit` |
| `PlayerTest` | 12 | 位置、负重/剩余容量、恰好满载、超重不变、只读快照、吃饼干及非法参数 |
| `RoomTest` | 7 | 出口插入顺序、替换保持位置、物品增删、总重量、快照、参数校验 |
| **合计（13 个测试类）** | **77** | **Failures: 0，Errors: 0，Skipped: 0** |

### 5.3 实际验证记录（2026-12-26）

- `mvn -B -ntp test`：`Tests run: 77, Failures: 0, Errors: 0, Skipped: 0`，`BUILD SUCCESS`。
- `mvn -B -ntp verify` 由 GitHub Actions 的 `Maven Tests` 工作流在功能提交上执行并通过（`conclusion: success`）。
- 使用 JDK 17 的 `javadoc -Xdoclint:all -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 ... -subpackages cn.edu.whut.sept.zuul`：退出码 0，无 doclint 报错；包、类、枚举、接口、构造器、方法和参数说明均可生成 API 文档。
- 实际命令行会话验证：启动欢迎与原游戏一致；`help` 列出全部 10 条命令；`take map` 后 `go south` 拾取 `monitor` 累计 7/8 kg；再 `take cable` 时提示超重且 `items` 显示 `cable` 仍在房间、背包为 map+monitor；`drop monitor`、`back`、`quit` 正常工作。
- 由于当前开发环境的 Maven 本地仓库位于工作区外且只读，本地测试命令额外使用 `-Dmaven.repo.local=...` 指向工作区内缓存目录；该参数属于个人环境设置，未写入仓库，GitHub Actions 和普通本机环境直接运行 `mvn test` 即可。

## 6. 代码规范与注释

- **命名：** 类/枚举/接口使用大驼峰，方法和字段使用小驼峰，常量全大写；命令关键字均为小写英文。布尔方法使用 `is`、`has`、`can` 等前缀（如 `isUnknown()`、`hasSecondWord()`、`canCarry()`）。
- **Javadoc：** 所有主代码类型、构造器、public/包级方法都有中文说明；统一使用 `@param`、`@return`、`@throws`，对非显然的格式、边界和状态约束做说明。`package-info.java` 提供包级说明。关键分支（例如仅成功移动入栈、输入耗尽返回 `quit`）使用简短行内注释解释原因。
- **格式：** UTF-8、LF、4 空格、Allman 大括号风格；每行保持合理长度，XML/YAML/Markdown 单独缩进。`.editorconfig` 把约定落地，`.gitignore` 避免提交构建产物。
- **设计规则：** 可变集合不直接外泄（`List.copyOf` 只读快照）；领域对象构造时校验参数；命令处理器单一职责；`CommandDispatcher`、`Parser`、`Game` 通过构造器注入依赖，便于替换和测试；使用枚举和 `EnumMap` 取代魔法字符串及分支链。

## 7. 版本管理过程与项目管理

`master` 作为稳定分支，从模板初始提交 `9c68839` 开始，每个阶段先本地编译/测试，再以独立主题提交并推送到个人 Fork。提交历史保留了真实的阶段性演进，而非最后一次性提交。

| 提交 | 类型 | 内容 |
|---|---|---|
| `68816ae` | chore | 迁移到 Maven 标准目录，添加 `pom.xml`、JUnit 5、`.editorconfig`，更新 `.gitignore` |
| `72c2890` | test | 添加 8 个基线特征测试，验证重构前行为 |
| `0eba6a0` | docs | 基线结构分析、UML 草图与报告初稿 |
| `0362253` | ci | 新增 Maven Tests GitHub Actions 工作流 |
| `a5d60c0` | docs | 为基线命令、解析器、房间、入口和包补充 Javadoc |
| `1b95ead` | refactor | 向 `Game`/`Parser` 注入控制台输入输出并保持测试通过 |
| `b5ff068` | refactor | 命令词枚举、处理器、分派器替换字符串 `if/else` 链；新增相关测试 |
| `a3d4e6b` | feat | `Item`、房间物品容器、房间描述扩展和 `look` 命令 |
| `8278e9f` | feat | `Player`、负重、`take`/`drop`/`items`、超重提示及相关测试 |
| `92b159d` | feat | `MagicCookie`、可注入随机摆放、`eat` 与容量增长及相关测试 |
| `32412f0` | feat | 导航历史栈与 `back` 命令及其边界测试 |
| `c02305c` | fix | 输入耗尽按 `quit` 优雅结束，增加回归测试 |

报告定稿和 README 运行说明更新另以文档提交记录。所有新增提交的作者均为 GitHub 账号 `HmmLIU`；远端 `master` 与本地同步。可执行 `git log --oneline 9c68839..HEAD` 查看完整历史。

过程体会：

1. **先让旧行为有测试，再改结构。** 基线特征测试帮助确认两轮重构没有改变玩家看到的原有玩法（新增物品信息和更多帮助行属于扩展，兼容性断言只固定原有内容）。
2. **测试性是设计属性。** 把输入、输出、随机源作为依赖注入，使超重、饼干位置等场景可重复；这种改动本身不增加玩法，却让后续每一步都能快速得到可信反馈。
3. **小步提交比一次性大改更安全。** 每个 `feat`/`refactor` 提交都能独立解释动机、对应一组测试，并在 GitHub Actions 上留下结果。
4. **职责驱动能抑制条件链膨胀。** 枚举与处理器让新增命令保持局部化，玩家、物品、房间各管自己的数据，`Game` 不需要知道容器内部如何存储。

## 8. 已知限制与后续改进

- 游戏保持命令行英文交互，尚未实现保存/读取进度、图形界面、网络多人或数据库；这些不是当前课程核心范围。
- 物品命令按单个单词名称匹配；同一容器存在同名物品时，`findItem`/`removeItem` 按插入顺序处理第一件。当前地图中除测试用重复物品外名称均唯一。
- `drop all` 中的 `all` 是保留参数，未支持一次指定数量或多个物品；`eat` 当前只接受魔法饼干这一种可食物。
- `Room` 与 `Player` 各自实现了按名称查找/移除物品的容器操作，未来可抽取共享的物品容器或组合类以进一步消除重复；当前规模下独立实现保持了领域语义清晰。
- 没有引入覆盖率门槛或静态分析强制门禁；后续可增加 JaCoCo 覆盖率报告、Checkstyle/SpotBugs 和 PR 必需检查。模板自带的旧版 super-linter 工作流保留，新增的 Maven Tests 是当前可靠的自动化测试门禁。

## 9. 结论

本次实践在个人 Fork 仓库中形成了一个可构建、可运行、可测试、可从历史追溯的 Java 工程。最终实现了要求的结构分析、UML 类图、全量 Javadoc、编码规范、命令分派重构和四项相互关联的功能扩展，并以 77 个通过的自动化测试验证了基线兼容性、功能正确性和关键边界。提交历史、GitHub Actions 与远程同步情况可在仓库中直接检查。
