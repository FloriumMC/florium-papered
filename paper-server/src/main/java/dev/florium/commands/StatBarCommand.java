package dev.florium.commands;

import ca.spottedleaf.common.time.TickData;
import ca.spottedleaf.common.time.TickTime;
import dev.florium.CoreFlorium;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.commands.arguments.OperationArgument;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class StatBarCommand extends Command {
    public StatBarCommand() {
        super("statbar");
    }

    static Component only_player = Component.text("Only players can use this command.").color(NamedTextColor.RED);
    static Component enabled = Component.text("Stat bar enabled.").color(NamedTextColor.GREEN);
    static Component disabled = Component.text("Stat bar disabled.").color(NamedTextColor.RED);
    static Set<ServerPlayer> enabledPlayers = new HashSet<>();
    static UUID bossBar = UUID.randomUUID();

    public static void update() {
        if (enabledPlayers.isEmpty()) return;
        double tps = Bukkit.getTPS()[0];
        long mem = ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024));
        float max = Runtime.getRuntime().maxMemory() / 1024f / 1024f;
        TickData.TickReportData reportData = MinecraftServer.getServer().tickTimes5s.generateTickReport(null, System.nanoTime(), MinecraftServer.getServer().tickRateManager().nanosecondsPerTick());
        ClientboundBossEventPacket packet = ClientboundBossEventPacket.createUpdateNamePacket(new ServerBossEvent(
            bossBar,
            net.minecraft.network.chat.Component.literal(String.format("tps: %.1f | ram: %s/%.0f mb | mspt: %.1f | timing: %s",
                tps, mem, max,
                reportData == null ? 0 : reportData.timePerTickData().segmentAll().average() * 1.0E-6D,
                    CoreFlorium.getTickTime() / 1_000_000)),
            BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.PROGRESS
        ));
        for (ServerPlayer player : enabledPlayers) {
            player.connection.send(packet);
        }
    }

    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String commandLabel, final @NotNull String @NotNull [] args) {
        if (!sender.hasPermission("floriumcore.statbar")) return false;
        if (sender instanceof Player plr) {
            ServerPlayer player = ((CraftPlayer)plr).getHandle();

            if (enabledPlayers.contains(player)) {
                enabledPlayers.remove(player);
                plr.sendMessage(disabled);

                player.connection.send(ClientboundBossEventPacket.createRemovePacket(bossBar));
            } else {
                enabledPlayers.add(player);
                plr.sendMessage(enabled);

                player.connection.send(ClientboundBossEventPacket.createAddPacket(new ServerBossEvent(
                    bossBar,
                    net.minecraft.network.chat.Component.empty(),
                    BossEvent.BossBarColor.WHITE,
                    BossEvent.BossBarOverlay.PROGRESS
                )));
            }
            return true;
        }
        sender.sendMessage(only_player);
        return true;
    }
}
