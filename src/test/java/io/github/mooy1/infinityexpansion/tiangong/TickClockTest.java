package io.github.mooy1.infinityexpansion.tiangong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TickClockTest {

    private static final int RATE = 10;

    /** 不降频：每 10 游戏刻 tick 一次，每次结算 1 刻。 */
    @Test
    void everyCycle() {
        long[] e = { 0, RATE / 2 };
        long total = 0;
        for (long t = RATE; t <= 72000; t += RATE) {
            int n = TickClock.advance(e, t, RATE, 1200);
            assertEquals(1, n);
            total += n;
        }
        assertEquals(7200, total);
    }

    /** 每两轮跳一轮：每次结算 2 刻，总数不变。 */
    @Test
    void everySecondCycle() {
        long[] e = { 0, RATE / 2 };
        long total = 0;
        for (long t = 2 * RATE; t <= 72000; t += 2 * RATE) {
            total += TickClock.advance(e, t, RATE, 1200);
        }
        assertEquals(7200, total);
    }

    /** 异步 ticker 读到的游戏刻有 ±1 抖动：长期总数仍准确，单次只会是 0..2。 */
    @Test
    void jitter() {
        long[] e = { 0, RATE / 2 };
        long total = 0;
        java.util.Random r = new java.util.Random(42);
        for (long t = RATE; t <= 72000; t += RATE) {
            int n = TickClock.advance(e, t + r.nextInt(3) - 1, RATE, 1200);
            assertTrue(n >= 0 && n <= 2);
            total += n;
        }
        assertTrue(Math.abs(total - 7200) <= 1, "total " + total);
    }

    /** 很久没被 tick：最多补 max 刻。 */
    @Test
    void capped() {
        long[] e = { 0, RATE / 2 };
        assertEquals(1200, TickClock.advance(e, 100_000, RATE, 1200));
        assertEquals(1, TickClock.advance(e, 100_000 + RATE, RATE, 1200));
    }

    /** 时钟回退（插件重载）：按一个周期算，不出负数。 */
    @Test
    void clockWentBack() {
        long[] e = { 5000, 0 };
        assertEquals(1, TickClock.advance(e, 10, RATE, 1200));
    }

}
