package cn.edu.whut.sept.zuul;

import java.util.Random;

/**
 * 测试用随机源：{@link #nextInt(int)} 总是返回构造时指定的合法值。
 */
final class FixedRandom extends Random
{
    private static final long serialVersionUID = 1L;

    private final int value;

    /**
     * 创建固定返回值的随机源。
     *
     * @param value 每次 {@code nextInt(bound)} 返回的数值
     */
    FixedRandom(int value)
    {
        this.value = value;
    }

    @Override
    public int nextInt(int bound)
    {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound must be positive");
        }
        if (value < 0 || value >= bound) {
            throw new IllegalArgumentException("fixed value is outside [0, " + bound + ")");
        }
        return value;
    }
}
