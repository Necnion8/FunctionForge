package com.gmail.necnionch.myplugin.functionforge.bukkit;

import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.Feature;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.logging.Level;

public final class FunctionForgePlugin extends JavaPlugin {

    private final List<Feature> features;

    public FunctionForgePlugin(List<Feature> features) {
        this.features = features;
    }

    @Override
    public void onEnable() {
        enableFeatures();

        if (!getServer().getOnlinePlayers().isEmpty()) {
            getServer().dispatchCommand(getServer().getConsoleSender(), "reload");
        }
    }

    @Override
    public void onDisable() {
        disableFeatures();
    }

    private void enableFeatures() {
        for (Feature feature : features) {
            try {
                feature.onEnable();
            } catch (Exception e) {
                getLogger().log(Level.WARNING, "Failed to enable " + feature.getName() + " feature", e);
            }
        }
    }

    private void disableFeatures() {
        for (Feature feature : features) {
            try {
                feature.onDisable();
            } catch (Exception e) {
                getLogger().log(Level.WARNING, "Failed to disable " + feature.getName() + " feature", e);
            }
        }
    }

}
