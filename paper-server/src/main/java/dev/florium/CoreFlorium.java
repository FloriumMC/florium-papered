package dev.florium;

import dev.florium.commands.StatBarCommand;
import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.util.permissions.DefaultPermissions;

public class CoreFlorium {
    public static void registerCommand(final DedicatedServer server) {
        DefaultPermissions.registerPermission("floriumcore.statbar", "Status bar of the server");

        server.server.getCommandMap().register("florium", new StatBarCommand());
    }
    private static int statusTicks;
    private static long startTick;
    private static long tickTime;

    public static void startTick() {
        startTick = System.nanoTime();
    }
    public static void endTick() {
        tick();
        tickTime = System.nanoTime() - startTick;
    }
    public static long getTickTime() {
        return tickTime;
    }

    private static void tick() {
        dev.florium.tick.VerticalTicks.get(Thread.currentThread()).drainMainQueue();
        if (++statusTicks % 5 == 0) {
            StatBarCommand.update();
        }
        FloriumScheduler.tick();
    }
}
