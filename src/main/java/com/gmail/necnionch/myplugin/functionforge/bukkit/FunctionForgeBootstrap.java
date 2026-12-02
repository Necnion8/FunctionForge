package com.gmail.necnionch.myplugin.functionforge.bukkit;

import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.EntityMotionFeature;
import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.Feature;
import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.LogFeature;
import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.MobTargetFeature;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public final class FunctionForgeBootstrap implements PluginBootstrap {

    private final List<Feature> features = new ArrayList<>();

    @Override
    public void bootstrap(BootstrapContext context) {
        loadFeatures();
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> registerCommands(event.registrar()));
    }

    @Override
    public @NonNull JavaPlugin createPlugin(@NonNull PluginProviderContext context) {
        return new FunctionForgePlugin(features);
    }

    private void loadFeatures() {
        features.add(new LogFeature());
        features.add(new MobTargetFeature());
        features.add(new EntityMotionFeature());
    }

    private void registerCommands(Commands commands) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("functionforge");
        features.forEach(f -> f.registerCommands(command));
        commands.register(command.build(), "FunctionForge feature commands", List.of("ff"));
    }

}