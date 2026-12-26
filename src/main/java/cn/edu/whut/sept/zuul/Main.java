package cn.edu.whut.sept.zuul;

/**
 * 命令行启动入口。
 *
 * <p>创建 {@link Game} 实例后调用 {@link Game#play()}，使游戏可以在标准控制台中独立运行。</p>
 */
public class Main
{

    /**
     * 启动 World of Zuul 游戏。
     *
     * @param args 命令行参数，当前未使用
     */
    public static void main(String[] args)
    {
        Game game = new Game();
        game.play();
    }
}
