package com.gmail.necnionch.myplugin.functionforge.bukkit.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

public class FunctionForgeConfig extends BukkitConfiguration {

    public FunctionForgeConfig(Plugin plugin) {
        super(plugin);
    }

    public ConfigurationSection getFeatureConfig(String key) {
        return config.getConfigurationSection("features." + key);
    }

}
