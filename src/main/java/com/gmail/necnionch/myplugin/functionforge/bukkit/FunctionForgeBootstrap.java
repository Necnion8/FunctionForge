package com.gmail.necnionch.myplugin.functionforge.bukkit;

import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.*;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public final class FunctionForgeBootstrap implements PluginBootstrap {

    private FunctionForgeFeatures features;

    @Override
    public void bootstrap(@NonNull BootstrapContext context) {
        features = new FunctionForgeFeatures(context);
        loadFeatures(context.getPluginMeta());

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            context.getLogger().info("Command registering!");
            features.registerCommands(event.registrar());
        });
    }

    @Override
    public @NonNull JavaPlugin createPlugin(@NonNull PluginProviderContext context) {
        return new FunctionForgePlugin(features);
    }

    private void loadFeatures(PluginMeta owner) {
        FunctionForgeFeatures.register(new LogFeature(owner));
        FunctionForgeFeatures.register(new MobTargetFeature(owner));
        FunctionForgeFeatures.register(new EntityMotionFeature(owner));
        FunctionForgeFeatures.register(new KnockbackFeature(owner));
        FunctionForgeFeatures.register(new EntityFriendlyFireFeature(owner));
        FunctionForgeFeatures.register(new PlayerRespawnFeature(owner));
        FunctionForgeFeatures.register(new EventsFeature(owner));
    }

}