package com.gmail.necnionch.myplugin.functionforge.bukkit.command;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.Nullable;

public class FFCommandSourceStack {

    private final CommandSourceStack sourceStack;
    private final net.minecraft.commands.CommandSourceStack nmsSourceStack;

    public FFCommandSourceStack(CommandSourceStack sourceStack, net.minecraft.commands.CommandSourceStack nmsSourceStack) {
        this.sourceStack = sourceStack;
        this.nmsSourceStack = nmsSourceStack;
    }

    public CommandSender getSender() {
        return sourceStack.getSender();
    }

    public @Nullable Entity getExecutor() {
        return sourceStack.getExecutor();
    }

    public Location getLocation() {
        return sourceStack.getLocation();
    }

    public CommandSourceStack getSourceStack() {
        return sourceStack;
    }

    public net.minecraft.commands.CommandSourceStack getNmsSourceStack() {
        return nmsSourceStack;
    }

    public void sendSuccess(Component component) {
        nmsSourceStack.sendSuccess(() -> PaperAdventure.asVanilla(component), false);
    }

    public void sendFailure(Component component) {
        nmsSourceStack.sendFailure(PaperAdventure.asVanilla(component));
    }

    public static FFCommandSourceStack of(CommandSourceStack sourceStack) {
        return new FFCommandSourceStack(sourceStack, (net.minecraft.commands.CommandSourceStack) sourceStack);
    }

}
