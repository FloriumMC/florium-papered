package io.papermc.paper.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.Random;
import net.minecraft.network.VarInt;
import net.minecraft.network.VarLong;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

@Normal
class VariableIntegerEncodingTest {
    @Test
    void matchesProtocolAtEveryLengthBoundaryAndForRandomValues() {
        ByteBuf expected = Unpooled.buffer();
        ByteBuf actual = Unpooled.buffer();
        try {
            for (int bit = 0; bit < 64; bit++) {
                long boundary = 1L << bit;
                for (int delta = -2; delta <= 2; delta++) {
                    verify(expected, actual, boundary + delta);
                    verify(expected, actual, -boundary + delta);
                }
            }
            Random random = new Random(0xD171E);
            for (int i = 0; i < 100_000; i++) {
                verify(expected, actual, random.nextLong());
                verify(expected, actual, random.nextLong() >>> random.nextInt(64));
            }
        } finally {
            expected.release();
            actual.release();
        }
    }

    @Test
    void expandsDirectBuffersAndRespectsSliceOffsets() {
        ByteBuf expected = Unpooled.buffer();
        ByteBuf direct = Unpooled.directBuffer(1);
        ByteBuf parent = Unpooled.buffer(64).writeZero(64);
        ByteBuf slice = parent.slice(7, 32);
        try {
            for (long value : new long[]{0, 127, 128, 16384, Integer.MAX_VALUE, Long.MAX_VALUE, Long.MIN_VALUE, -1}) {
                verify(expected, direct, value);
                verify(expected, slice, value);
            }
            assertEquals(0, parent.getByte(6));
            assertEquals(0, parent.getByte(39));
        } finally {
            expected.release();
            direct.release();
            parent.release();
        }
    }

    private static void verify(ByteBuf expected, ByteBuf actual, long value) {
        expected.clear().writeByte(42);
        actual.clear().writeByte(42);
        writeReference(expected, value);
        assertSame(actual, VarLong.write(actual, value));
        assertEquals(expected, actual, "VarLong " + value);
        actual.readByte();
        assertEquals(value, VarLong.read(actual));
        assertEquals(0, actual.readableBytes());

        int intValue = (int) value;
        expected.clear().writeByte(42);
        actual.clear().writeByte(42);
        writeReference(expected, Integer.toUnsignedLong(intValue));
        assertSame(actual, VarInt.write(actual, intValue));
        assertEquals(expected, actual, "VarInt " + intValue);
        actual.readByte();
        assertEquals(intValue, VarInt.read(actual));
        assertEquals(0, actual.readableBytes());
    }

    private static void writeReference(ByteBuf output, long value) {
        while ((value & ~0x7FL) != 0) {
            output.writeByte((int) (value & 0x7F) | 0x80);
            value >>>= 7;
        }
        output.writeByte((int) value);
    }
}
