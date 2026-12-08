package com.gmail.necnionch.myplugin.functionforge.bukkit.util;

import com.gmail.necnionch.myplugin.functionforge.bukkit.command.BukkitCommandSourceStackBuilder;
import com.gmail.necnionch.myplugin.functionforge.bukkit.command.FunctionParameters;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalInt;
import java.util.function.Consumer;

@SuppressWarnings("unused")
public final class FunctionExecutor {

    private final CommandSender sender;
    private final CommandSourceStack source;
    private final FunctionParameters parameters;
    private final Consumer<BukkitCommandSourceStackBuilder> senderBuilder;

    private FunctionExecutor(Builder builder) {
        this.sender = builder.sender;
        this.source = builder.source;
        this.parameters = builder.parameters;
        this.senderBuilder = builder.senderBuilder;
    }

    public static Builder builder() {
        return new Builder();
    }

    public OptionalInt execute(Identifier functionId) {
        return executeCommand(functionId, false);
    }

    public OptionalInt executeTag(Identifier tagId) {
        return executeCommand(tagId, true);
    }

    public OptionalInt execute(NamespacedKey functionId) {
        return executeCommand(FFUtil.convertFromNamespacedKey(functionId), false);
    }

    public OptionalInt executeTag(NamespacedKey tagId) {
        return executeCommand(FFUtil.convertFromNamespacedKey(tagId), true);
    }

    private OptionalInt executeCommand(Identifier targetId, boolean tag) {
        MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
        ServerFunctionManager manager = server.getFunctions();

        if (tag) {
            if (manager.getTag(targetId).isEmpty()) {
                return OptionalInt.empty();
            }
        } else {
            if (manager.get(targetId).isEmpty()) {
                return OptionalInt.empty();
            }
        }

        CommandSourceStack commandSource = source;
        if (commandSource == null) {
            CommandSender effectiveSender = sender != null ? sender : Bukkit.getConsoleSender();
            commandSource = VanillaCommandWrapper
                    .getListener(effectiveSender)
                    .withSuppressedOutput();

            if (senderBuilder != null) {
                BukkitCommandSourceStackBuilder cssBuilder =
                        BukkitCommandSourceStackBuilder.of(commandSource);

                senderBuilder.accept(cssBuilder);
                commandSource = cssBuilder.build();
            }
        }

        // Build command
        String command = "function " + (tag ? "#" : "") + targetId;
        if (parameters != null && !parameters.isEmpty()) {
            command += " " + parameters.toCompoundTag();
        }

        int[] result = new int[1];
        boolean[] received = new boolean[1];
        server.getCommands().performPrefixedCommand(
                commandSource
                        .withPermission(LevelBasedPermissionSet.GAMEMASTER)
                        .withCallback((success, value) -> {
                            if (success) {
                                result[0] = value;
                                received[0] = true;
                            }
                        }),
                command
        );

        return received[0] ? OptionalInt.of(result[0]) : OptionalInt.empty();
    }


    public static final class Builder {

        private CommandSender sender;
        private CommandSourceStack source;
        private FunctionParameters parameters;
        private Consumer<BukkitCommandSourceStackBuilder> senderBuilder;

        private Builder() {
        }

        public Builder sender(CommandSourceStack source) {
            this.source = source;
            this.sender = null;
            this.senderBuilder = null;
            return this;
        }

        public Builder sender(CommandSender sender) {
            this.source = null;
            this.sender = sender;
            return this;
        }

        public Builder sender(@Nullable CommandSender sender, Consumer<BukkitCommandSourceStackBuilder> builder) {
            this.source = null;
            this.sender = sender;
            this.senderBuilder = builder;
            return this;
        }

        public Builder sender(Consumer<BukkitCommandSourceStackBuilder> sender) {
            this.source = null;
            this.sender = null;
            this.senderBuilder = sender;
            return this;
        }

        public Builder params(FunctionParameters parameters) {
            this.parameters = parameters;
            return this;
        }

        public Builder params(FunctionParameters.Builder parameters) {
            this.parameters = parameters.build();
            return this;
        }

        public FunctionExecutor build() {
            return new FunctionExecutor(this);
        }

    }

}