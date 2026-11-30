package com.gmail.necnionch.myplugin.functionforge.bukkit;

import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.plugin.java.JavaPlugin;

public final class FunctionForgePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        test();
    }

    @Override
    public void onDisable() {
    }

    private void test() {
        MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();

        // NMS 接続確認
        getLogger().info("NMS connection successful!");

        // NMS のメソッド呼び出し
        String version = server.getServerVersion();
        int playerCount = server.getPlayerCount();

        getLogger().info("NMS version: " + version);
        getLogger().info("NMS player count: " + playerCount);
    }

}
