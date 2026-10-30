package ru.florium;

import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.command.Command;

public class CoreFlorium {
    public static void registerCommand(final DedicatedServer server) {
        server.server.getCommandMap().register("florium", new ru.florium.commands.StatBarCommand());
    }
    private static int statusTicks;

    public static void tick() {
        if (++statusTicks % 5 == 0) {
            ru.florium.commands.StatBarCommand.update();
        }
        FloriumScheduler.tick();
    }
}
