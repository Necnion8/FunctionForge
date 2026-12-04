package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.command.FFCommandSourceStack;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class KnockbackFeature extends Feature implements Listener {

    private final Set<Player> projectileKnockback = new HashSet<>();

    public KnockbackFeature(PluginMeta owner) {
        super(owner, "knockback");
    }

    @Override
    public void onEnable() {
        super.onEnable();
        projectileKnockback.clear();
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        LiteralArgumentBuilder<CommandSourceStack> b = Commands.literal("knockback");
        b.then(Commands.literal("projectile")
                .then(Commands.argument("players", ArgumentTypes.players())
                        .then(Commands.argument("knockback", BoolArgumentType.bool())
                                .executes(this::executeProjectile)
                        )
                )
        );
        builder.then(b);
    }

    private int executeProjectile(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        List<Player> players = context.getArgument("players", PlayerSelectorArgumentResolver.class).resolve(context.getSource());
        if (players.isEmpty()) return 0;

        List<Player> changed = new ArrayList<>();
        Boolean knockback = context.getArgument("knockback", boolean.class);
        if (knockback) {
            for (Player player : players) {
                if (projectileKnockback.add(player))
                    changed.add(player);
            }
        } else {
            for (Player player : players) {
                if (projectileKnockback.remove(player))
                    changed.add(player);
            }
        }

        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());
        if (changed.isEmpty()) {
            source.sendFailure(Component.text("対象のノックバックは" + (knockback ? "有効" : "無効") + "になっています"));
        } else {
            TextComponent.Builder m = Component.text();
            if (changed.size() == 1) {
                m.append(changed.getFirst().teamDisplayName()).append(Component.text("による"));
            } else {
                m.append(Component.text(changed.size() + "体の"));
            }
            m.append(Component.text("ノックバックを" + (knockback ? "有効" : "無効") + "にしました"));
            source.sendSuccess(m.build());
        }
        return changed.size();
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (!EntityType.FISHING_BOBBER.equals(projectile.getType())) return;

        if (!(projectile.getShooter() instanceof Player shooter)) return;
        if (!projectileKnockback.contains(shooter)) return;

        if (!(event.getHitEntity() instanceof Damageable hitEntity)) return;
        hitEntity.damage(1.0E-4D, DamageSource.builder(DamageType.THROWN)
                .withDamageLocation(projectile.getLocation())
                .withCausingEntity(shooter)
                .withDirectEntity(projectile)
                .build());
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Projectile projectile))
            return;

        switch (projectile.getType()) {
            case SNOWBALL, EGG, ENDER_PEARL, FISHING_BOBBER -> {}
            default -> {
                return;
            }
        }

        if (!(projectile.getShooter() instanceof Player shooter)) return;
        if (!projectileKnockback.contains(shooter)) return;

        event.setDamage(1.0E-4D);
    }

}
