package com.gmail.necnionch.myplugin.functionforge.bukkit.command.argument;

import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FFUtil;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

public final class ComponentArgument implements CustomArgumentType.Converted<Component, String> {

    @Override
    public @NonNull StringArgumentType getNativeType() {
        return StringArgumentType.greedyString();
    }

    @Override
    public @NonNull Component convert(@NonNull String input) throws CommandSyntaxException {
        try {
            return FFUtil.GSON_SERIALIZER.deserialize(input);
        } catch (JsonParseException e) {
            throw new CommandSyntaxException(
                    new SimpleCommandExceptionType(new LiteralMessage("Invalid component JSON")),
                    new LiteralMessage(e.getMessage())
            );
        }
    }
}