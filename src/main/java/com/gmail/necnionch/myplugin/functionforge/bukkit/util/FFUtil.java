package com.gmail.necnionch.myplugin.functionforge.bukkit.util;

import com.gmail.necnionch.myplugin.functionforge.bukkit.command.BukkitCommandSourceStackBuilder;
import com.google.gson.JsonSyntaxException;
import io.papermc.paper.text.PaperComponents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.entity.Entity;

import java.io.IOException;
import java.util.function.Consumer;

@SuppressWarnings({"unused", "UnusedReturnValue"})
public class FFUtil {

    public final static GsonComponentSerializer GSON_SERIALIZER = GsonComponentSerializer.gson();

    /**
     * Deserialize and resolve Minecraft tellraw JSON.
     *
     * @param jsonString        JSON component
     * @param context           command execution context
     * @param scoreboardSubject entity used for score resolution
     */
    public static Component deserializeAndResolveComponentJson(String jsonString, CommandSender context, Entity scoreboardSubject) throws JsonSyntaxException, IOException {
        Component component = deserializeComponentJson(jsonString);
        return resolveComponent(component, context, scoreboardSubject);
    }

    public static Component deserializeAndResolveComponentJson(String jsonString, CommandSender context) throws JsonSyntaxException, IOException {
        Entity subject = context instanceof Entity entity ? entity : null;
        return deserializeAndResolveComponentJson(jsonString, context, subject);
    }

    public static Component deserializeComponentJson(String jsonString) throws JsonSyntaxException {
        return GSON_SERIALIZER.deserialize(jsonString);
    }

    public static Component resolveComponent(Component component, CommandSender context, Entity scoreboardSubject) throws IOException {
        return PaperComponents.resolveWithContext(component, context, scoreboardSubject, true);
    }

    public static Component resolveComponent(Component component, CommandSender context) throws IOException {
        Entity subject = context instanceof Entity entity ? entity : null;
        return PaperComponents.resolveWithContext(component, context, subject, true);
    }

    public static NamespacedKey convertToNamespacedKey(Identifier id) {
        return new NamespacedKey(id.getNamespace(), id.getPath());
    }

    public static Identifier convertFromNamespacedKey(NamespacedKey key) {
        return Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey());
    }

    public static boolean executeFunction(CommandSourceStack source, Identifier functionId) {
        MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
        ServerFunctionManager manager = server.getFunctions();

        CommandFunction<CommandSourceStack> function = manager.get(functionId).orElse(null);
        if (function == null) return false;

        manager.execute(function, source);
        return true;
    }

    public static boolean executeFunction(CommandSender sender, Identifier functionId, Consumer<BukkitCommandSourceStackBuilder> builder) {
        BukkitCommandSourceStackBuilder sourceBuilder = BukkitCommandSourceStackBuilder.of(
                VanillaCommandWrapper.getListener(sender)
                        .withMaximumPermission(LevelBasedPermissionSet.GAMEMASTER)
                        .withSuppressedOutput()
        );
        builder.accept(sourceBuilder);
        return executeFunction(sourceBuilder.build(), functionId);
    }

    public static boolean executeFunction(CommandSender sender, Identifier functionId) {
        return executeFunction(sender, functionId, b -> {
        });
    }

    public static boolean executeFunction(CommandSender sender, NamespacedKey functionId, Consumer<BukkitCommandSourceStackBuilder> builder) {
        return executeFunction(sender, convertFromNamespacedKey(functionId), builder);
    }

    public static boolean executeFunction(CommandSender sender, NamespacedKey functionId) {
        return executeFunction(sender, functionId, b -> {});
    }

}
