package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.command.argument.ComponentArgument;
import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FFUtil;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.Nullable;

import java.io.IOException;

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

    public LogFeature(PluginMeta owner) {
        super(owner, "log");
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        LiteralArgumentBuilder<CommandSourceStack> b = Commands.literal("log");
        b.then(Commands.argument("message", new ComponentArgument())
                .executes(this::executeInfo)
        );
        b.then(Commands.literal("info")
                .then(Commands.argument("message", new ComponentArgument())
                        .executes(this::executeInfo))
        );
        b.then(Commands.literal("warn")
                .then(Commands.argument("message", new ComponentArgument())
                        .executes(this::executeWarning)
                )
        );
        b.then(Commands.literal("error")
                .then(Commands.argument("message", new ComponentArgument())
                        .executes(this::executeError)
                )
        );
        b.then(Commands.literal("debug")
                .then(Commands.argument("message", new ComponentArgument())
                        .executes(this::executeDebug)
                )
        );
        builder.then(b);
    }

    public void send(Level level, Component component, @Nullable CommandContext<CommandSourceStack> context) {
        ConsoleCommandSender sender = getPlugin().getServer().getConsoleSender();
        component = Component.text("[" + getPlugin().getName() + "/")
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

    private Component resolveMessage(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Component component = context.getArgument("message", Component.class);
        try {
            return FFUtil.resolveComponent(component, context.getSource().getSender());
        } catch (IOException e) {
            throw new CommandSyntaxException(
                    new SimpleCommandExceptionType(new LiteralMessage("Invalid component JSON")),
                    new LiteralMessage(e.getMessage())
            );
        }
    }

    private int executeInfo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Component message = resolveMessage(context);
        send(Level.INFO, message);
        return Command.SINGLE_SUCCESS;
    }

    private int executeWarning(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Component message = resolveMessage(context);
        send(Level.WARNING, message);
        return Command.SINGLE_SUCCESS;
    }

    private int executeDebug(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Component message = resolveMessage(context);
        send(Level.DEBUG, message, context);
        return Command.SINGLE_SUCCESS;
    }

    private int executeError(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Component message = resolveMessage(context);
        send(Level.ERROR, message);
        return Command.SINGLE_SUCCESS;
    }

}
