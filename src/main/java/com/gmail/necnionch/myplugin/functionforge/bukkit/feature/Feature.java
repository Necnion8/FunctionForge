package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.FunctionForgePlugin;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;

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

    public abstract String getName();

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
    }

}
