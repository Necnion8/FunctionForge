package com.gmail.necnionch.myplugin.functionforge.bukkit;

import com.gmail.necnionch.myplugin.functionforge.bukkit.config.FunctionForgeConfig;
import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.Feature;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class FunctionForgePlugin extends JavaPlugin implements Listener {

    private final FunctionForgeConfig config = new FunctionForgeConfig(this);
    private final FunctionForgeFeatures features;

    public FunctionForgePlugin(FunctionForgeFeatures features) {
        this.features = features;
    }

    @Override
    public void onEnable() {
        features.enableFeatures();
//        loadFeaturesConfig();
        getServer().getPluginManager().registerEvents(this, this);
        features.setInstance();

        if (!getServer().getOnlinePlayers().isEmpty()) {
            getServer().dispatchCommand(getServer().getConsoleSender(), "reload");
        }
    }

    @Override
    public void onDisable() {
        features.removeInstance();
        features.disableFeatures();
    }

    @SuppressWarnings("unused")
    private void loadFeaturesConfig() {
        config.load();
        for (Feature feature : FunctionForgeFeatures.getFeatures()) {
            try {
                feature.onConfigLoad();
            } catch (Exception e) {
                getLogger().log(Level.WARNING, "Failed to load " + feature.getName() + " feature", e);
            }
        }
    }

    public ConfigurationSection getFeatureConfig(String key) {
        return config.getFeatureConfig(key);
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        if (equals(event.getPlugin())) return;

        PluginMeta owner = event.getPlugin().getPluginMeta();
        if (!features.disableFeatures(owner).isEmpty()) {
            features.refreshCommands();
        }
    }

}
