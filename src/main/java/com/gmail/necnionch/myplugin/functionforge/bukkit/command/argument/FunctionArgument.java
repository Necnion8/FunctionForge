package com.gmail.necnionch.myplugin.functionforge.bukkit.command.argument;

import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FFUtil;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class FunctionArgument implements CustomArgumentType<Identifier, String> {

    private static final SimpleCommandExceptionType EXPECTED_FUNCTION = new SimpleCommandExceptionType(new LiteralMessage("Expected function identifier"));
    private static final DynamicCommandExceptionType INVALID_IDENTIFIER = new DynamicCommandExceptionType(input -> new LiteralMessage("Invalid function identifier: " + input));
    private static final DynamicCommandExceptionType UNKNOWN_FUNCTION = new DynamicCommandExceptionType(id -> new LiteralMessage("Unknown function: " + id));

    public static RequiredArgumentBuilder<CommandSourceStack, Identifier> argument(String name) {
        return Commands.argument(name, new FunctionArgument());
    }

    @Override
    public @NonNull ArgumentType<String> getNativeType() {
        return StringArgumentType.greedyString();
    }

    @Override
    public @NonNull Identifier parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();

        while (reader.canRead() && !Character.isWhitespace(reader.peek())) {
            reader.skip();
        }

        String input = reader.getString().substring(start, reader.getCursor());
        if (input.isEmpty()) throw EXPECTED_FUNCTION.createWithContext(reader);

        Identifier id = Identifier.tryParse(input);
        if (id == null) {
            reader.setCursor(start);
            throw INVALID_IDENTIFIER.createWithContext(reader, input);
        }

        return id;
    }

    @Override
    public <S> @NonNull CompletableFuture<Suggestions> listSuggestions(@NonNull CommandContext<S> context, SuggestionsBuilder builder) {
        ServerFunctionManager manager = getManager();
        String remaining = builder.getRemaining();

        for (Identifier id : manager.getFunctionNames()) {
            String candidate = id.toString();
            if (candidate.startsWith(remaining)) builder.suggest(candidate);
        }

        return builder.buildFuture();
    }

    @Override
    public @NonNull Collection<String> getExamples() {
        return List.of("minecraft:tick", "minecraft:load", "myplugin:respawn");
    }

    private static ServerFunctionManager getManager() {
        MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
        return server.getFunctions();
    }

    public static Identifier getIdentifier(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Identifier.class);
    }

    public static NamespacedKey getNamespacedKey(CommandContext<CommandSourceStack> context, String name) {
        return FFUtil.convertToNamespacedKey(context.getArgument(name, Identifier.class));
    }

    public static CommandFunction<net.minecraft.commands.CommandSourceStack> resolve(Identifier id) throws CommandSyntaxException {
        return getManager().get(id).orElseThrow(() -> UNKNOWN_FUNCTION.create(id));
    }

}
