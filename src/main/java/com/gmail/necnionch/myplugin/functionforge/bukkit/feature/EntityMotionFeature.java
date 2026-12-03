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
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class EntityMotionFeature extends Feature {

    private static final double MAX_SPEED = 512.0;
    private static final double MAX_SPEED_SQ = MAX_SPEED * MAX_SPEED;

    private static boolean isFinite(Vector vector) {
        return Double.isFinite(vector.getX())
                && Double.isFinite(vector.getY())
                && Double.isFinite(vector.getZ());
    }

    public EntityMotionFeature(PluginMeta owner) {
        super(owner, "entity_motion");
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        LiteralArgumentBuilder<CommandSourceStack> b = Commands.literal("motion");
        b.then(Commands.literal("set")
                .then(Commands.argument("entities", ArgumentTypes.entities())
                        .then(Commands.argument("x value", FloatArgumentType.floatArg())
                                .then(Commands.argument("y value", FloatArgumentType.floatArg())
                                        .then(Commands.argument("z value", FloatArgumentType.floatArg())
                                                .executes(argumentParsed(true, true, true))
                                        )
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
        );
        b.then(Commands.literal("add")
                .then(Commands.argument("entities", ArgumentTypes.entities())
                        .then(Commands.argument("x", FloatArgumentType.floatArg())
                                .then(Commands.argument("y", FloatArgumentType.floatArg())
                                        .then(Commands.argument("z", FloatArgumentType.floatArg())
                                                .executes(c -> executeModify(c, Vector::add))
                                        )
                                )
                        )
                )
        );
        b.then(Commands.literal("mul")
                .then(Commands.argument("entities", ArgumentTypes.entities())
                        .then(Commands.argument("x", FloatArgumentType.floatArg())
                                .then(Commands.argument("y", FloatArgumentType.floatArg())
                                        .then(Commands.argument("z", FloatArgumentType.floatArg())
                                                .executes(c -> executeModify(c, Vector::multiply))
                                        )
                                )
                        )
                )
        );
        builder.then(b);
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

    private int executeModify(CommandContext<CommandSourceStack> context, VelocityModifier modifier) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        if (entities.isEmpty()) return 0;

        float x = context.getArgument("x", float.class);
        float y = context.getArgument("y", float.class);
        float z = context.getArgument("z", float.class);
        Vector motion = new Vector(x, y, z);

        for (Entity entity : entities) {
            Vector velocity = modifier.apply(entity.getVelocity().clone(), motion);

            double lengthSq = velocity.lengthSquared();
            if (lengthSq > MAX_SPEED_SQ) {
                double scale = MAX_SPEED / Math.sqrt(lengthSq);
                velocity.multiply(scale);
            }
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

    private interface VelocityModifier {
        Vector apply(Vector v1, Vector v2);
    }

}
