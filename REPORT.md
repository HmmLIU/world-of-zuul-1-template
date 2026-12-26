# World of Zuul 课程实践报告

> 课程：软件工程实践一　|　仓库：<https://github.com/HmmLIU/world-of-zuul-1-template>
>
> 文档状态：基线分析初稿。后续将随重构、功能实现和测试进展持续更新。

## 1. 任务与范围

本次实践在个人 Fork 仓库中完成，原模板仓库只作为上游参考。任务不只是扩充游戏功能，还要求在 GitHub
上留下可追踪的软件工程过程，包括工程搭建、基线测试、设计文档、代码标注、重构、功能迭代和测试验证。

依据模板 `README.md`，最终成果包括：

1. 样例工程的结构说明和 UML 类图；
2. 对全部源代码的 Javadoc 标注以及统一的编码规范；
3. 对样例工程设计缺陷的改进，以及约 3 项相互衔接的功能扩充；
4. 可重复执行的 JUnit 单元测试；
5. 位于仓库根目录的本报告。

《类的设计》（附件第 7 章，书页 149–180）中的练习不要求全部实现。本工程选择其中与 README 直接相关的
主线：先建立基线测试，再按“封装—降低耦合—责任驱动—重构—扩充—再测试”的顺序演进。

## 2. 基线工程结构分析

### 2.1 代码组成

基线工程是一个纯 Java 控制台程序，源文件位于 `src/cn/edu/whut/sept/zuul`，包名为
`cn.edu.whut.sept.zuul`，共有 6 个类、约 300 行代码。模板未提供构建文件和测试。

| 类 | 职责 | 关键成员 |
|---|---|---|
| `Main` | 程序入口 | 创建 `Game` 并调用 `play()` |
| `Game` | 游戏流程控制和房间、解析器的组装 | `parser`、`currentRoom`、`play()`、`processCommand()`、`goRoom()`、`quit()` |
| `Parser` | 读取一行输入并切分出前两个单词，校验命令词 | `commands`、`reader`、`getCommand()`、`showCommands()` |
| `CommandWords` | 保存合法命令词列表，判断命令是否合法，打印命令列表 | `validCommands = {go, quit, help}` |
| `Command` | 表示一次输入解析结果 | `commandWord`、`secondWord`、`isUnknown()`、`hasSecondWord()` |
| `Room` | 表示房间，保存描述和方向到相邻房间的映射 | `description`、`exits`、`setExit()`、`getExit()`、`getLongDescription()` |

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
    Game o-- Room : 当前房间
    Game ..> Command : 使用
    Parser *-- CommandWords : 组合
    Parser ..> Command : 创建
    Room o-- Room : 出口指向相邻房间
```

### 2.3 基线运行逻辑

`Main` 创建 `Game`；`Game` 构造时调用 `createRooms()` 创建 5 个房间并建立双向出口，再创建 `Parser`。
`play()` 打印欢迎语和当前房间长描述，随后循环读取命令，直到 `quit` 没有多余参数时结束。

```text
                     lecture theater
                            |
                         west|east
                            |
campus pub ---- east|west - outside - south|north ---- computing lab ---- east|west ---- computing admin office
```

支持的基线命令：

| 命令 | 行为 |
|---|---|
| `go <direction>` | 沿当前房间的出口移动，成功时打印新房间长描述 |
| `help` | 打印固定帮助文字以及合法命令词 |
| `quit` | 无参数时结束游戏；带参数时提示 `Quit what?` 并继续 |
| 其他 | 提示 `I don't know what you mean...` 并继续 |

`Parser` 只取输入行的前两个单词；`go` 缺方向时提示 `Go where?`，出口不存在时提示 `There is no door!`。

### 2.4 基线已有的优点

- `Room` 已使用 `HashMap<String, Room>` 保存出口，没有为每个方向单独声明字段，基本具备按方向扩展出口的能力。
- `Room.getLongDescription()` 集中生成房间长描述，`Game` 没有重复拼接出口文本。
- `Game` 的中文 Javadoc 较完整，为后续标注提供了风格示例。
- 类数量少、职责边界总体清晰，适合作为小步重构的起点。

## 3. 基线问题与改进方向

| 编号 | 现象 | 影响 | 改进思路 |
|---|---|---|---|
| D1 | `Game.processCommand()` 使用字符串比较的 `if/else` 链分派命令 | 每条新命令都要修改同一方法，方法持续膨胀 | 用命令枚举表示命令词，用分派器注册处理器 |
| D2 | 帮助文本由 `CommandWords.showAll()` 直接打印；新增命令容易漏改帮助 | 行为正确性依赖开发者记忆，属于隐性耦合 | 命令词和用法集中在枚举中，帮助文本由同一数据源生成 |
| D3 | `Game`、`Parser` 固定使用 `System.in` / `System.out` 并通过无参构造器互相创建 | 难以注入脚本化输入和捕获输出，测试脆弱 | 提供可注入的输入、输出构造器，生产入口仍使用标准流 |
| D4 | 除 `Game` 外缺少类、方法和参数说明 | 可读性和可维护性不足 | 按 Javadoc 规范补齐包、类、方法、参数和返回值说明 |
| D5 | 出口来自 `HashMap.keySet()` | 出口显示顺序不稳定，不利于测试和界面一致性 | 使用保持插入顺序的映射，并统一描述格式 |
| D6 | 没有构建配置和单元测试；输入结束时直接抛出异常 | 无法自动验证重构，用户体验不完整 | 引入 Maven + JUnit 5，先写基线特征测试，并为文件结束提供优雅退出 |
| D7 | 所有状态集中在 `Game`，没有玩家、物品等实体 | 难以表达位置、负重等玩家职责 | 引入 `Player`、`Item` 等有明确职责的领域类 |

## 4. 后续演进计划

1. 建立基线特征测试并验证全部通过；
2. 注入控制台输入输出，解除测试对全局标准流的依赖；
3. 以命令枚举、`CommandHandler` 和分派器替换 `if/else` 分派；
4. 逐步实现房间物品与 `look`、玩家与背包、魔法饼干，以及多步 `back`；
5. 每个阶段补充与设计相应的测试并更新本报告；
6. 最后整理运行说明、测试统计、设计图和过程总结。
