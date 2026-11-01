package io.papermc.paper.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import java.lang.reflect.Method;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Tag("Normal")
class CommandNodeEnumerationTest {
    @Test
    void preservesDistinctEqualNodesAndSharedRedirects() throws Exception {
        RootCommandNode<Object> root = new RootCommandNode<>();
        CommandNode<Object> first = LiteralArgumentBuilder.<Object>literal("same").build();
        CommandNode<Object> second = LiteralArgumentBuilder.<Object>literal("same").build();
        assertEquals(first, second);
        root.addChild(LiteralArgumentBuilder.<Object>literal("a").then(first).build());
        root.addChild(LiteralArgumentBuilder.<Object>literal("b").then(second).build());
        root.addChild(LiteralArgumentBuilder.<Object>literal("alias").redirect(first).build());
        Method enumerate = ClientboundCommandsPacket.class.getDeclaredMethod("enumerateNodes", RootCommandNode.class);
        enumerate.setAccessible(true);
        @SuppressWarnings("unchecked")
        Reference2IntMap<CommandNode<Object>> ids = (Reference2IntMap<CommandNode<Object>>) enumerate.invoke(null, root);
        assertEquals(6, ids.size());
        assertNotEquals(ids.getInt(first), ids.getInt(second));
        assertEquals(0, ids.getInt(root));
    }
}
