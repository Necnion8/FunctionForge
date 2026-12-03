package com.gmail.necnionch.myplugin.functionforge.bukkit;

import com.gmail.necnionch.myplugin.functionforge.bukkit.feature.Feature;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.PaperCommands;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

@SuppressWarnings({"unused", "UnusedReturnValue"})
public class FunctionForgeFeatures {

    private static final List<Feature> FEATURES = new ArrayList<>();
    private static @Nullable FunctionForgeFeatures instance;

    public static boolean register(Feature feature) {
        if (FEATURES.contains(feature)) return false;
        FEATURES.add(feature);

        if (instance != null) {
            instance.handleEnableFeature(feature);
            instance.refreshCommands();
        }
        return true;
    }

    public static boolean unregister(Feature feature) {
        if (instance == null) {
            return FEATURES.remove(feature);
        }
        return instance.disableFeature(feature);
    }

    public static boolean unregister(PluginMeta owner) {
        if (instance == null) {
            return FEATURES.removeIf(feature -> owner.equals(feature.getOwner()));
        }
        return !instance.disableFeatures(owner).isEmpty();
    }

    public static List<Feature> getFeatures() {
        return Collections.unmodifiableList(FEATURES);
    }


    @SuppressWarnings("UnstableApiUsage")
    private final BootstrapContext context;
    private @Nullable Set<String> registeredCommandLabels;

    public FunctionForgeFeatures(@SuppressWarnings("UnstableApiUsage") BootstrapContext context) {
        this.context = context;
    }

    protected ComponentLogger getLogger() {
        //noinspection UnstableApiUsage
        return context.getLogger();
    }

    private LiteralArgumentBuilder<CommandSourceStack> createCommand() {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("functionforge");
        FEATURES.forEach(f -> f.registerCommands(command));
        getLogger().info("Features: {}", FEATURES.stream().map(Feature::getName).collect(Collectors.joining(", ")));
        return command;
    }

    public void registerCommands(Commands commands) {
        registeredCommandLabels = commands.register(
                context.getPluginMeta(),
                createCommand().build(),
                "FunctionForge feature commands",
                List.of("ff")
        );
    }

    public void refreshCommands() {
        getLogger().info("Commands refreshing");
        PaperCommands registrar = PaperCommands.INSTANCE;
        var root = registrar.getDispatcherInternal().getRoot();

        registrar.setValid();
        try {
            if (registeredCommandLabels != null) {
                registeredCommandLabels.forEach(root::removeCommand);
                registeredCommandLabels = null;
            }
            registerCommands(registrar);

        } finally {
            registrar.invalidate();
        }

    }

    private void handleEnableFeature(Feature feature) {
        try {
            feature.onEnable();
        } catch (Exception e) {
            getLogger().warn("Failed to enable {} feature", feature.getName(), e);
        }
    }

    public void enableFeatures() {
        FEATURES.forEach(this::handleEnableFeature);
    }

    private void handleDisableFeature(Feature feature) {
        try {
            feature.onDisable();
        } catch (Exception e) {
            getLogger().warn("Failed to disable {} feature", feature.getName(), e);
        }
    }

    public void disableFeatures(boolean remove) {
        FEATURES.forEach(this::handleDisableFeature);
        if (remove) {
            FEATURES.clear();
        }
    }

    public void disableFeatures() {
        disableFeatures(true);
    }

    public boolean disableFeature(Feature feature) {
        if (!FEATURES.remove(feature)) return false;
        handleDisableFeature(feature);
        return true;
    }

    public Collection<Feature> disableFeatures(PluginMeta owner) {
        List<Feature> removed = new ArrayList<>();
        for (Iterator<Feature> it = FEATURES.iterator(); it.hasNext(); ) {
            Feature feature = it.next();
            if (!owner.equals(feature.getOwner())) continue;
            handleDisableFeature(feature);
            it.remove();
            removed.add(feature);
        }
        return removed;
    }

    public void setInstance() {
        FunctionForgeFeatures.instance = this;
    }

    public void removeInstance() {
        FunctionForgeFeatures.instance = null;
    }

}
