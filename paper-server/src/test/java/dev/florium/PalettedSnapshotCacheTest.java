package dev.florium;

import io.netty.buffer.Unpooled;
import net.minecraft.core.IdMapper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

@Normal
class PalettedSnapshotCacheTest {
    static PalettedContainer<Integer> palette() {
        final IdMapper<Integer> values = new IdMapper<>();
        for (int i = 0; i < 32; ++i) {
            values.add(i);
        }
        return new PalettedContainer<>(0, Strategy.createForBlockStates(values), null);
    }

    @Test
    void unchangedSourceSharesOneCopyAndWritesPreserveOldSnapshots() {
        final PalettedContainer<Integer> source = palette();
        final PalettedContainer<Integer> original = source.florium$readSnapshot();
        assertSame(original, source.florium$readSnapshot());
        source.getAndSet(1, 2, 3, 0);
        assertSame(original, source.florium$readSnapshot());
        source.getAndSetUnchecked(1, 2, 3, 1);
        final PalettedContainer<Integer> changed = source.florium$readSnapshot();
        assertNotSame(original, changed);
        assertEquals(0, original.get(1, 2, 3));
        assertEquals(1, changed.get(1, 2, 3));
        source.set(1, 2, 3, 2);
        assertEquals(1, changed.get(1, 2, 3));
        assertEquals(2, source.florium$readSnapshot().get(1, 2, 3));
        final PalettedContainer<Integer> beforeDirect = source.florium$readSnapshot();
        source.set(37, 3);
        assertNotSame(beforeDirect, source.florium$readSnapshot());
        assertEquals(0, beforeDirect.get(37));
        assertEquals(3, source.florium$readSnapshot().get(37));
    }

    @Test
    void packetReadInvalidatesCopiedAndReusedStorage() {
        final PalettedContainer<Integer> source = palette();
        final PalettedContainer<Integer> replacement = palette();
        source.set(1, 2, 3, 1); // Match replacement's palette configuration to exercise storage reuse.
        replacement.set(0, 0, 0, 7);
        final PalettedContainer<Integer> snapshot = source.florium$readSnapshot();
        final FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            replacement.write(buffer, null, 0);
            source.read(buffer);
        } finally {
            buffer.release();
        }
        assertNotSame(snapshot, source.florium$readSnapshot());
        assertEquals(0, snapshot.get(0, 0, 0));
        assertEquals(7, source.florium$readSnapshot().get(0, 0, 0));
        assertEquals(1, snapshot.get(1, 2, 3));
        assertEquals(0, source.florium$readSnapshot().get(1, 2, 3));
    }
}
