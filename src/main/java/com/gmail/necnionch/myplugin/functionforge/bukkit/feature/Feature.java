package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.FunctionForgePlugin;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.Server;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import java.util.logging.Logger;

@SuppressWarnings("unused")
public abstract class Feature {

    private static FunctionForgePlugin plugin;
    private final PluginMeta owner;
    private final String name;

    public Feature(PluginMeta owner, String name) {
        this.owner = owner;
        this.name = name;
    }

    protected FunctionForgePlugin getPlugin() {
        if (plugin == null) {
            plugin = FunctionForgePlugin.getPlugin(FunctionForgePlugin.class);
        }
        return plugin;
    }

    protected Logger getLogger() {
        return getPlugin().getLogger();
    }

    protected ConfigurationSection getConfig() {
        return getPlugin().getFeatureConfig(getName());
    }

    protected Server getServer() {
        return getPlugin().getServer();
    }


    public final String getName() {
        return this.name;
    }

    public final PluginMeta getOwner() {
        return this.owner;
    }

    public void onEnable() {
        if (this instanceof Listener) {
            getServer().getPluginManager().registerEvents((Listener) this, getPlugin());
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
