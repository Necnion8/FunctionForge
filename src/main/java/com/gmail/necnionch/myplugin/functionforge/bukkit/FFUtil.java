package com.gmail.necnionch.myplugin.functionforge.bukkit;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

public class FFUtil {

    public final static GsonComponentSerializer GSON_SERIALIZER = GsonComponentSerializer.gson();

    public static Component deserializeJson(String jsonString) {
        return GSON_SERIALIZER.deserialize(jsonString);
    }

}
