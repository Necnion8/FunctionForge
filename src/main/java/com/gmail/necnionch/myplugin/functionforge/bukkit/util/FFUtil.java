package com.gmail.necnionch.myplugin.functionforge.bukkit.util;

import com.google.gson.JsonSyntaxException;
import io.papermc.paper.text.PaperComponents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.resources.Identifier;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;

import java.io.IOException;
import java.util.OptionalInt;
import java.util.UUID;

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

    public static FunctionExecutor.Builder executeFunction() {
        return FunctionExecutor.builder();
    }

    public static OptionalInt executeFunction(Identifier functionId) {
        return executeFunction().build().execute(functionId);
    }

    public static OptionalInt executeFunction(NamespacedKey functionId) {
        return  executeFunction().build().execute(functionId);
    }

    public static OptionalInt executeFunctionTag(Identifier tagId) {
        return executeFunction().build().executeTag(tagId);
    }

    public static OptionalInt executeFunctionTag(NamespacedKey tagId) {
        return executeFunction().build().executeTag(tagId);
    }

    public static int[] convertUuidToIntArray(UUID uuid) {
        long most = uuid.getMostSignificantBits();
        long least = uuid.getLeastSignificantBits();

        return new int[]{
                (int) (most >>> 32),
                (int) most,
                (int) (least >>> 32),
                (int) least
        };
    }

}
