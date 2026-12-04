package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.command.FFCommandSourceStack;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.*;

public class EntityFriendlyFireFeature extends Feature implements Listener {

    private final Map<UUID, Set<UUID>> groups = new HashMap<>();

    public EntityFriendlyFireFeature(PluginMeta owner) {
        super(owner, "entity_friendlyfire");
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        LiteralArgumentBuilder<CommandSourceStack> b = Commands.literal("friendlyfire");
        b.then(Commands.literal("group")
                .then(Commands.argument("entities", ArgumentTypes.entities())
                        .executes(this::executeGroup)
                )
        );
        b.then(Commands.literal("remove")
                .then(Commands.argument("entities", ArgumentTypes.entities())
                        .executes(this::executeRemove)
                )
        );
        builder.then(b);
    }

    private int executeGroup(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        if (entities.isEmpty()) return 0;

        Set<UUID> targets = new HashSet<>();
        entities.stream()
                .map(Entity::getUniqueId)
                .forEach(targets::add);

        addGroup(targets);
        source.sendSuccess(Component.text(targets.size() + "体のエンティティをグループ化しました"));
        return targets.size();
    }

    private int executeRemove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Entity> entities = context.getArgument("entities", EntitySelectorArgumentResolver.class).resolve(context.getSource());
        if (entities.isEmpty()) return 0;

        Set<UUID> targets = new HashSet<>();
        entities.stream()
                .map(Entity::getUniqueId)
                .forEach(targets::add);

        int removed = removeGroups(targets);
        if (removed == 0) {
            source.sendFailure(Component.text("指定されたエンティティはグループに所属していません"));
            return 0;
        }

        source.sendSuccess(Component.text(removed + "体のエンティティのグループを解除しました"));
        return removed;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        Entity attacker = event.getDamager();
        Entity victim = event.getEntity();

        if (attacker instanceof Projectile projectile) {
            if (!(projectile.getShooter() instanceof Entity shooter)) return;
            attacker = shooter;

        } else if (attacker instanceof TNTPrimed tnt) {
            attacker = tnt.getSource();
            if (attacker == null) return;
        }

        if (isGroupMember(attacker.getUniqueId(), victim.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    /**
     * 指定された UUID を新しいグループに登録する。
     * <p>
     * 既存のグループに所属している場合は、先に解除する。
     */
    public void addGroup(Collection<UUID> targets) {
        if (targets.isEmpty()) return;

        Set<UUID> members = new HashSet<>(targets);

        removeGroups(members);

        Set<UUID> group = new HashSet<>(members);

        for (UUID uuid : group) {
            groups.put(uuid, group);
        }
    }

    /**
     * 指定された UUID を所属グループから解除する。
     *
     * @return 実際に解除されたエンティティ数
     */
    public int removeGroups(Collection<UUID> targets) {
        int removed = 0;
        for (UUID uuid : new HashSet<>(targets)) {
            Set<UUID> group = groups.remove(uuid);
            if (group == null) continue;

            group.remove(uuid);
            removed++;
        }

        return removed;
    }

    /**
     * 2つの UUID が同じグループに所属しているか判定する。
     */
    public boolean isGroupMember(UUID target1, UUID target2) {
        Set<UUID> group = groups.get(target1);
        return group != null && group.contains(target2);
    }

}
