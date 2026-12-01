package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.FFUtil;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.Nullable;

public class LogFeature extends Feature {

    public enum Level {

        INFO("INF", NamedTextColor.WHITE),
        WARNING("WRN", NamedTextColor.GOLD),
        ERROR("ERR", NamedTextColor.RED),
        DEBUG("DBG", NamedTextColor.LIGHT_PURPLE);

        private final String label;
        private final NamedTextColor color;

        Level(String label, NamedTextColor color) {
            this.label = label;
            this.color = color;
        }

        public String getLabel() {
            return label;
        }

        public NamedTextColor getColor() {
            return color;
        }
    }

    @Override
    public String getName() {
        return "log";
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.literal("log")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(this::executeInfo)
                )
                .then(Commands.literal("info")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(this::executeInfo)
                        )
                )
                .then(Commands.literal("warn")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(this::executeWarning)
                        )
                )
                .then(Commands.literal("error")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(this::executeError)
                        )
                )
                .then(Commands.literal("debug")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(this::executeDebug)
                        )
                )
        );
    }

    public void send(Level level, Component component, @Nullable CommandContext<CommandSourceStack> context) {
        ConsoleCommandSender sender = getOwner().getServer().getConsoleSender();
        component = Component.text("[" + getOwner().getName() + "/")
                .append(Component.text(level.getLabel(), level.getColor()))
                .append(Component.text("] "))
                .append(component.colorIfAbsent(level.getColor()));

        if (context != null) {
            component = component.append(Component.text(" {", NamedTextColor.DARK_AQUA))
                    .append(Component.text("e=", NamedTextColor.GRAY));
            CommandSourceStack source = context.getSource();

            Entity executor = source.getExecutor();
            component = component.append(Component.text(executor != null ? executor.getUniqueId().toString() : "null", NamedTextColor.GRAY));
            if (executor != null) {
                component = component.append(Component.text("@" + executor.getName(), NamedTextColor.WHITE));
            }

            Location location = source.getLocation();
            component = component.append(Component.text(", w=", NamedTextColor.GRAY))
                    .append(Component.text(location.getWorld().getName(), NamedTextColor.WHITE))
                    .append(Component.text(", x=", NamedTextColor.GRAY))
                    .append(Component.text(location.getBlockX(), NamedTextColor.WHITE))
                    .append(Component.text(", y=", NamedTextColor.GRAY))
                    .append(Component.text(location.getBlockY(), NamedTextColor.WHITE))
                    .append(Component.text(", z=", NamedTextColor.GRAY))
                    .append(Component.text(location.getBlockZ(), NamedTextColor.WHITE))
                    .append(Component.text(", y=", NamedTextColor.GRAY))
                    .append(Component.text(location.getYaw(), NamedTextColor.WHITE))
                    .append(Component.text(", p=", NamedTextColor.GRAY))
                    .append(Component.text(location.getPitch(), NamedTextColor.WHITE))
                    .append(Component.text("}", NamedTextColor.DARK_AQUA))
            ;
        }
        sender.sendMessage(component);
    }

    public void send(Level level, Component component) {
        send(level, component, null);
    }

    private Component deserializeJson(String jsonString) {
        try {
            return FFUtil.deserializeJson(jsonString);
        } catch (JsonSyntaxException e) {
            return Component.text(jsonString);
        }
    }

    private int executeInfo(CommandContext<CommandSourceStack> context) {
        send(Level.INFO, deserializeJson(context.getArgument("message", String.class)));
        return Command.SINGLE_SUCCESS;
    }

    private int executeWarning(CommandContext<CommandSourceStack> context) {
        send(Level.WARNING, deserializeJson(context.getArgument("message", String.class)));
        return Command.SINGLE_SUCCESS;
    }

    private int executeDebug(CommandContext<CommandSourceStack> context) {
        send(Level.DEBUG, deserializeJson(context.getArgument("message", String.class)), context);
        return Command.SINGLE_SUCCESS;
    }

    private int executeError(CommandContext<CommandSourceStack> context) {
        send(Level.ERROR, deserializeJson(context.getArgument("message", String.class)));
        return Command.SINGLE_SUCCESS;
    }

}
