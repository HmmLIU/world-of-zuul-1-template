package cn.edu.whut.sept.zuul;

/**
 * 单个游戏命令的处理策略。
 *
 * <p>处理器只负责执行一条已经识别出来的命令，并返回游戏是否应当结束。
 * {@link Game} 通过方法引用把具体处理逻辑注册到分派器，避免在分派方法中编写不断增长的条件链。</p>
 */
@FunctionalInterface
public interface CommandHandler
{
    /**
     * 执行命令。
     *
     * @param command 已经识别的命令及其可选参数
     * @return 游戏处理该命令后应当结束则返回 {@code true}，否则返回 {@code false}
     */
    boolean execute(Command command);
}
