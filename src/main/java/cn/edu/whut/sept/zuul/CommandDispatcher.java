package cn.edu.whut.sept.zuul;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * 命令词到命令处理器的分派器。
 *
 * <p>分派器以 {@link EnumMap} 保存处理器，因此查找命令处理器与命令数量无关，不需要逐个比较字符串。
 * 新增命令时只需增加枚举常量并注册一个处理器，不需要修改 {@code Game#processCommand}。</p>
 */
public final class CommandDispatcher
{
    private final Map<CommandWord, CommandHandler> handlers = new EnumMap<>(CommandWord.class);

    /**
     * 注册命令处理器。
     *
     * @param word 要注册的非未知命令词
     * @param handler 该命令的处理策略
     * @throws NullPointerException 当任一参数为 {@code null} 时抛出
     * @throws IllegalArgumentException 当命令词为 {@link CommandWord#UNKNOWN} 或重复注册同一命令时抛出
     */
    public void register(CommandWord word, CommandHandler handler)
    {
        Objects.requireNonNull(word, "word");
        Objects.requireNonNull(handler, "handler");
        if (word.isUnknown()) {
            throw new IllegalArgumentException("UNKNOWN cannot be registered as a command");
        }
        if (handlers.putIfAbsent(word, handler) != null) {
            throw new IllegalArgumentException("Handler already registered for command: " + word.getWord());
        }
    }

    /**
     * 把命令交给与之对应的处理器。
     *
     * @param command 要执行的命令
     * @return 处理器返回值：{@code true} 表示游戏应结束
     * @throws NullPointerException 当命令为 {@code null} 时抛出
     * @throws IllegalArgumentException 当命令未被识别或没有注册该命令的处理器时抛出
     */
    public boolean dispatch(Command command)
    {
        Objects.requireNonNull(command, "command");
        if (command.isUnknown()) {
            throw new IllegalArgumentException("Cannot dispatch an unknown command");
        }
        CommandHandler handler = handlers.get(command.getCommandWord());
        if (handler == null) {
            throw new IllegalArgumentException(
                    "No handler registered for command: " + command.getCommandWord().getWord());
        }
        return handler.execute(command);
    }

    /**
     * 判断是否已经为指定命令词注册处理器。
     *
     * @param word 待查询的命令词
     * @return 已注册时返回 {@code true}；{@code null} 或未注册时返回 {@code false}
     */
    public boolean supports(CommandWord word)
    {
        return word != null && handlers.containsKey(word);
    }
}
