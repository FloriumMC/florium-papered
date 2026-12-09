package dev.florium;

import java.lang.reflect.Field;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

@Normal
class PathfindingMemoryTest {
    @Test
    void clearingHeapReleasesParentsAndAllowsNodeReuse() throws Exception {
        final BinaryHeap heap = new BinaryHeap();
        final Node node = new Node(0, 0, 0);
        node.cameFrom = new Node(1, 0, 0);
        heap.insert(node);
        heap.clear();
        assertEquals(-1, node.heapIdx);
        final Field storage = BinaryHeap.class.getDeclaredField("heap");
        storage.setAccessible(true);
        for (final Node retained : (Node[])storage.get(heap)) {
            assertNull(retained);
        }
        heap.insert(node);
        assertSame(node, heap.pop());
    }
}
