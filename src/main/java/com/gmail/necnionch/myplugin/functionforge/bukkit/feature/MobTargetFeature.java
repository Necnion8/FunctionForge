package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FFCommandSourceStack;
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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MobTargetFeature extends Feature{

    @Override
    public String getName() {
        return "mob_target";
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.literal("target")
                .then(Commands.literal("get")
                        .then(Commands.argument("entities", ArgumentTypes.entities())
                                .executes(c -> executeGetEntities(c, false))
                                .then(Commands.argument("targets", ArgumentTypes.entities())
                                        .executes(c -> executeGetEntities(c, true))
                                )
                        )
                )
                .then(Commands.literal("set")
                        .then(Commands.argument("entities", ArgumentTypes.entities())
                                .then(Commands.argument("target", ArgumentTypes.entity())
                                        .executes(this::executeSetEntities)
                                )
                        )
                )
                .then(Commands.literal("force")
                        .then(Commands.argument("entities", ArgumentTypes.entities())
                                .then(Commands.argument("target", ArgumentTypes.entity())
                                        .executes(this::executeForceEntities)
                                )
                        )
                )
                .then(Commands.literal("remove")
                        .then(Commands.argument("entities", ArgumentTypes.entities())
                                .executes(c -> executeRemoveEntities(c, false))
                                .then(Commands.argument("targets", ArgumentTypes.entities())
                                        .executes(c -> executeRemoveEntities(c, true))
                                )
                        )
                )
        );
    }

    private int executeGetEntities(CommandContext<CommandSourceStack> context, boolean hasTargets) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        List<Entity> targets = hasTargets ? context.getArgument("targets", EntitySelectorArgumentResolver.class).resolve(context.getSource()) : null;

        List<Mob> mobs = entities.stream()
                .filter(Mob.class::isInstance)
                .map(Mob.class::cast)
                .filter(mob -> mob.getTarget() != null)
                .filter(mob -> targets == null || targets.contains(mob.getTarget()))
                .toList();

        if (mobs.isEmpty()) {
            if (entities.isEmpty()) return 0;
            if (1 < entities.size()) {
                source.sendFailure(Component.text(entities.size() + "体のエンティティはターゲットしていません"));
            } else if (entities.getFirst() instanceof Mob) {
                source.sendFailure(Component.text()
                        .append(entities.getFirst().teamDisplayName())
                        .append(Component.text("はターゲットしていません"))
                        .build());
            } else {
                source.sendFailure(Component.text()
                        .append(entities.getFirst().teamDisplayName())
                        .append(Component.text("はターゲット可能なエンティティではありません"))
                        .build());
            }
            return 0;
        }

        TextComponent.Builder m = Component.text();
        if (mobs.size() == 1) {
            m.append(mobs.getFirst().teamDisplayName()).append(Component.text("は"));
        } else {
            m.append(Component.text(mobs.size() + "体のエンティティが"));
        }

        Set<LivingEntity> targetedEntities = mobs.stream().map(e -> ((Mob) e).getTarget()).collect(Collectors.toSet());
        if (targetedEntities.size() == 1) {
            m.append(targetedEntities.iterator().next().teamDisplayName());
        } else {
            m.append(Component.text(targetedEntities.size() + "体のエンティティ"));
        }
        source.sendSuccess(m.append(Component.text("をターゲットしています")).build());
        return mobs.size();
    }

    private int executeSetEntities(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        List<Entity> targets = context.getArgument("target", EntitySelectorArgumentResolver.class).resolve(context.getSource());

        if (targets.isEmpty() || !(targets.getFirst() instanceof LivingEntity target)) {
            source.sendFailure(Component.text()
                    .append(targets.getFirst().teamDisplayName())
                    .append(Component.text("にターゲットできません"))
                    .build());
            return 0;
        }

        List<Mob> mobs = entities.stream()
                .filter(Mob.class::isInstance)
                .map(Mob.class::cast)
                .filter(mob -> mob.getTarget() == null)
                .toList();

        if (mobs.isEmpty()) {
            if (entities.isEmpty()) return 0;

            if (1 < entities.size()) {
                source.sendFailure(Component.text(entities.size() + "体のエンティティにターゲットを設定できません"));
            } else if (entities.getFirst() instanceof Mob) {
                source.sendFailure(Component.text()
                        .append(entities.getFirst().teamDisplayName())
                        .append(Component.text("は既にターゲットしています"))
                        .build());
            } else {
                source.sendFailure(Component.text()
                        .append(entities.getFirst().teamDisplayName())
                        .append(Component.text("はターゲット可能なエンティティではありません"))
                        .build());
            }
            return 0;
        }

        mobs.forEach(mob -> mob.setTarget(target));

        TextComponent.Builder m = Component.text();
        if (mobs.size() == 1) {
            m.append(mobs.getFirst().teamDisplayName());
        } else {
            m.append(Component.text(mobs.size() + "体のエンティティ"));
        }

        source.sendSuccess(m
                .append(Component.text("が"))
                .append(target.teamDisplayName())
                .append(Component.text("をターゲットしました"))
                .build());

        return mobs.size();
    }

    private int executeForceEntities(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        List<Entity> targets = context.getArgument("target", EntitySelectorArgumentResolver.class).resolve(context.getSource());

        if (targets.isEmpty() || !(targets.getFirst() instanceof LivingEntity target)) {
            source.sendFailure(Component.text()
                    .append(targets.getFirst().teamDisplayName())
                    .append(Component.text("にターゲットできません"))
                    .build());
            return 0;
        }

        List<Mob> mobs = entities.stream()
                .filter(Mob.class::isInstance)
                .map(Mob.class::cast)
                .toList();

        if (mobs.isEmpty()) {
            if (entities.isEmpty()) return 0;

            if (1 < entities.size()) {
                source.sendFailure(Component.text(entities.size() + "体のエンティティはターゲット可能ではありません"));
            } else {
                source.sendFailure(Component.text()
                        .append(entities.getFirst().teamDisplayName())
                        .append(Component.text("はターゲット可能なエンティティではありません"))
                        .build());
            }
            return 0;
        }

        mobs.forEach(mob -> mob.setTarget(target));

        TextComponent.Builder m = Component.text();
        if (mobs.size() == 1) {
            m.append(mobs.getFirst().teamDisplayName());
        } else {
            m.append(Component.text(mobs.size() + "体のエンティティ"));
        }

        source.sendSuccess(m
                .append(Component.text("が"))
                .append(target.teamDisplayName())
                .append(Component.text("をターゲットしました"))
                .build());

        return mobs.size();
    }

    private int executeRemoveEntities(CommandContext<CommandSourceStack> context, boolean hasTargets) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        List<Entity> targets = hasTargets ? context.getArgument("targets", EntitySelectorArgumentResolver.class).resolve(context.getSource()) : null;

        List<Mob> mobs = entities.stream()
                .filter(Mob.class::isInstance)
                .map(Mob.class::cast)
                .filter(mob -> mob.getTarget() != null)
                .filter(mob -> targets == null || targets.contains(mob.getTarget()))
                .toList();

        if (mobs.isEmpty()) {
            if (entities.isEmpty()) return 0;

            if (1 < entities.size()) {
                source.sendFailure(Component.text(entities.size() + "体のエンティティはターゲットしていません"));
            } else if (entities.getFirst() instanceof Mob) {
                source.sendFailure(Component.text()
                        .append(entities.getFirst().teamDisplayName())
                        .append(Component.text("はターゲットしていません"))
                        .build());
            } else {
                source.sendFailure(Component.text()
                        .append(entities.getFirst().teamDisplayName())
                        .append(Component.text("はターゲット可能なエンティティではありません"))
                        .build());
            }
            return 0;
        }

        mobs.forEach(mob -> mob.setTarget(null));

        TextComponent.Builder m = Component.text();
        if (mobs.size() == 1) {
            m.append(mobs.getFirst().teamDisplayName());
        } else {
            m.append(Component.text(mobs.size() + "体のエンティティ"));
        }

        source.sendSuccess(m
                .append(Component.text("のターゲットを解除しました"))
                .build());

        return mobs.size();
    }

}
