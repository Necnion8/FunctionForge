package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FFCommandSourceStack;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class EntityMotionFeature extends Feature {

    @Override
    public String getName() {
        return "entity_motion";
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.literal("motion")
                .then(Commands.literal("set")
                        .then(Commands.argument("entities", ArgumentTypes.entities())
                                .then(Commands.argument("x value", FloatArgumentType.floatArg())
                                        .then(Commands.argument("y value", FloatArgumentType.floatArg())
                                                .then(Commands.argument("z value", FloatArgumentType.floatArg())
                                                        .executes(argumentParsed(true, true, true))
                                                )
                                        )
                                )
                                .then(Commands.literal("x")
                                        .then(Commands.argument("x value", FloatArgumentType.floatArg())
                                                .executes(argumentParsed(true, false, false))
                                        )
                                )
                                .then(Commands.literal("y")
                                        .then(Commands.argument("y value", FloatArgumentType.floatArg())
                                                .executes(argumentParsed(false, true, false))
                                        )
                                )
                                .then(Commands.literal("z")
                                        .then(Commands.argument("z value", FloatArgumentType.floatArg())
                                                .executes(argumentParsed(false, false, true))
                                        )
                                )
                        )
                )
                .then(Commands.literal("add")
                        .then(Commands.argument("entities", ArgumentTypes.entities())
                                .then(Commands.argument("x", FloatArgumentType.floatArg())
                                        .then(Commands.argument("y", FloatArgumentType.floatArg())
                                                .then(Commands.argument("z", FloatArgumentType.floatArg())
                                                        .executes(this::executeAdd)
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private int executeSet(CommandContext<CommandSourceStack> context, @Nullable Float x, @Nullable Float y, @Nullable Float z) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        if (entities.isEmpty()) return 0;

        for (Entity entity : entities) {
            Vector velocity = entity.getVelocity();
            if (x != null) {
                velocity.setX(x);
            }
            if (y != null) {
                velocity.setY(y);
            }
            if (z != null) {
                velocity.setZ(z);
            }
            entity.setVelocity(velocity);
        }

        TextComponent.Builder m = Component.text();
        m.append(entities.size() == 1 ? entities.getFirst().teamDisplayName() : Component.text(entities.size() + "体"));
        m.append(Component.text("の速度を変更しました"));
        source.sendSuccess(m.build());
        return entities.size();
    }

    private int executeAdd(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        if (entities.isEmpty()) return 0;

        float x = context.getArgument("x", float.class);
        float y = context.getArgument("y", float.class);
        float z = context.getArgument("z", float.class);
        Vector motion = new Vector(x, y, z);

        for (Entity entity : entities) {
            Vector velocity = entity.getVelocity().add(motion);
            entity.setVelocity(velocity);
        }

        TextComponent.Builder m = Component.text();
        m.append(entities.size() == 1 ? entities.getFirst().teamDisplayName() : Component.text(entities.size() + "体"));
        m.append(Component.text("の速度を変更しました"));
        source.sendSuccess(m.build());
        return entities.size();
    }

    private Command<CommandSourceStack> argumentParsed(boolean parseX, boolean parseY, boolean parseZ) {
        return context -> {
            Float x = parseX ? context.getArgument("x value", float.class) : null;
            Float y = parseY ? context.getArgument("y value", float.class) : null;
            Float z = parseZ ? context.getArgument("z value", float.class) : null;
            return executeSet(context, x, y, z);
        };
    }

}
