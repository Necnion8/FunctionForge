package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.FunctionForgePlugin;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Server;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import java.util.logging.Logger;

public abstract class Feature {

    private static FunctionForgePlugin plugin;

    protected FunctionForgePlugin getOwner() {
        if (plugin == null) {
            plugin = FunctionForgePlugin.getPlugin(FunctionForgePlugin.class);
        }
        return plugin;
    }

    protected Logger getLogger() {
        return getOwner().getLogger();
    }

    protected ConfigurationSection getConfig() {
        return getOwner().getFeatureConfig(getName());
    }

    protected Server getServer() {
        return getOwner().getServer();
    }


    public abstract String getName();

    public void onEnable() {
        if (this instanceof Listener) {
            getServer().getPluginManager().registerEvents((Listener) this, getOwner());
        }
    }

    public void onDisable() {
        if (this instanceof Listener) {
            HandlerList.unregisterAll((Listener) this);
        }
    }

    public void onConfigLoad() {
    }

    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
    }

}
