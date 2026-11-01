package io.papermc.paper.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import net.minecraft.network.VarInt;
import net.minecraft.network.VarLong;

/** Synthetic codec cost only; no claim about server TPS or representative traffic. */
public final class DivineCodecBenchmark {
    private static volatile long sink;

    public static void main(String[] args) {
        Random random = new Random(0xD171E);
        long[] small = new long[65_536];
        long[] mixed = new long[small.length];
        long[] full = new long[small.length];
        for (int i = 0; i < small.length; i++) {
            small[i] = random.nextInt(128);
            mixed[i] = switch (i % 4) {
                case 0 -> random.nextInt(128);
                case 1 -> random.nextInt(16_384);
                case 2 -> random.nextInt(2_097_152);
                default -> random.nextLong();
            };
            full[i] = random.nextLong();
        }
        for (boolean longs : new boolean[]{false, true}) {
            compare("small", small, longs);
            compare("mixed", mixed, longs);
            compare("full-range", full, longs);
        }
    }

    private static void compare(String name, long[] values, boolean longs) {
        ByteBuf output = Unpooled.buffer(values.length * 10);
        try {
            for (int i = 0; i < 12; i++) {
                run(values, output, longs, false);
                run(values, output, longs, true);
            }
            long[] before = new long[9];
            long[] after = new long[9];
            for (int i = 0; i < before.length; i++) {
                // Alternate order to reduce systematic warmup/temperature bias.
                if ((i & 1) == 0) {
                    before[i] = run(values, output, longs, false);
                    after[i] = run(values, output, longs, true);
                } else {
                    after[i] = run(values, output, longs, true);
                    before[i] = run(values, output, longs, false);
                }
            }
            Arrays.sort(before);
            Arrays.sort(after);
            System.out.printf(Locale.ROOT, "%s %s: baseline %.2f ns/value, imported %.2f ns/value, ratio %.3f%n",
                longs ? "VarLong" : "VarInt", name, before[4] / (double) (values.length * 8),
                after[4] / (double) (values.length * 8), after[4] / (double) before[4]);
        } finally {
            output.release();
        }
    }

    private static long run(long[] values, ByteBuf output, boolean longs, boolean optimized) {
        long checksum = 0;
        long elapsed = 0;
        for (int repeat = 0; repeat < 8; repeat++) {
            output.clear();
            long start = System.nanoTime();
            for (long value : values) {
                if (optimized) {
                    if (longs) {
                        VarLong.write(output, value);
                    } else {
                        VarInt.write(output, (int) value);
                    }
                } else if (longs) {
                    referenceLong(output, value);
                } else {
                    referenceInt(output, (int) value);
                }
            }
            elapsed += System.nanoTime() - start;
            // Observe every byte outside the timed region; clearing per value can let
            // the JIT eliminate stores and turn the one-byte baseline into a no-op.
            checksum += io.netty.buffer.ByteBufUtil.hashCode(output);
        }
        sink = checksum;
        return elapsed;
    }

    private static void referenceInt(ByteBuf output, int value) {
        if ((value & (0xFFFFFFFF << 7)) == 0) {
            output.writeByte(value);
        } else if ((value & (0xFFFFFFFF << 14)) == 0) {
            output.writeShort((value & 0x7F | 0x80) << 8 | (value >>> 7));
        } else {
            referenceIntSlow(output, value);
        }
    }

    private static void referenceIntSlow(ByteBuf output, int value) {
        while ((value & -128) != 0) {
            output.writeByte(value & 0x7F | 0x80);
            value >>>= 7;
        }
        output.writeByte(value);
    }

    private static void referenceLong(ByteBuf output, long value) {
        while ((value & -128L) != 0) {
            output.writeByte((int) (value & 0x7F) | 0x80);
            value >>>= 7;
        }
        output.writeByte((int) value);
    }
}
