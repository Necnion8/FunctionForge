package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.command.FFCommandSourceStack;
import com.gmail.necnionch.myplugin.functionforge.bukkit.command.FunctionParameters;
import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FFUtil;
import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FunctionExecutor;
import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.minecraft.resources.Identifier;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class EventsFeature extends Feature implements Listener {

    private interface ArgumentHandler<V> {
        int run(FFCommandSourceStack source, V value) throws CommandSyntaxException;
    }

    private static int withBoolean(CommandContext<CommandSourceStack> context, @Nullable String argumentName, ArgumentHandler<Boolean> handler) throws CommandSyntaxException {
        Boolean argumentValue = argumentName != null ? BoolArgumentType.getBool(context, argumentName) : null;
        return handler.run(FFCommandSourceStack.of(context.getSource()), argumentValue);
    }

    public enum Functions {
        PROJECTILE_HIT(Identifier.tryBuild(FUNCTION_NAMESPACE, "on_event/projectile_hit")),
        PROJECTILE_HIT_AT_ENTITY(Identifier.tryBuild(FUNCTION_NAMESPACE, "on_event/projectile_hit_at_entity")),
        PROJECTILE_HIT_AT_BLOCK(Identifier.tryBuild(FUNCTION_NAMESPACE, "on_event/projectile_hit_at_block")),
        INTERACT(Identifier.tryBuild(FUNCTION_NAMESPACE, "on_event/interact")),
        ;

        private final Identifier tagId;

        Functions(Identifier functionTagId) {
            this.tagId = functionTagId;
        }

    }

    private static final SimpleCommandExceptionType NOT_EVENT_CALLING = new SimpleCommandExceptionType(new LiteralMessage("イベント中のfunction内から実行できます。"));
    private static final String FUNCTION_NAMESPACE = "functionforge";
    private @Nullable Event currentEvent;

    public EventsFeature(PluginMeta owner) {
        super(owner, "events");
    }

    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        LiteralArgumentBuilder<CommandSourceStack> b = Commands.literal("event");

        b.then(Commands.literal("cancelled")
                .executes(c -> withBoolean(c, null, this::executeCancelled))
                .then(Commands.argument("state", BoolArgumentType.bool())
                        .executes(c -> withBoolean(c, "state", this::executeCancelled))
                )
        );

        builder.then(b);
    }

    private Event requiresEvent() throws CommandSyntaxException {
        if (currentEvent == null) {
            throw NOT_EVENT_CALLING.create();
        }
        return currentEvent;
    }


    private int executeCancelled(FFCommandSourceStack source, @Nullable Boolean cancelled) throws CommandSyntaxException {
        if (!(requiresEvent() instanceof Cancellable event)) {
            return -1;
        }

        if (cancelled == null) {
            cancelled = event.isCancelled();
        } else {
            event.setCancelled(cancelled);
        }
        return cancelled ? 1 : 0;
    }


    @EventHandler(priority = EventPriority.LOWEST)
    public void onProjectileHit(ProjectileHitEvent event) {
        currentEvent = event;
        try {
            Projectile projectile = event.getEntity();
            FunctionParameters.Builder params = FunctionParameters.builder()
                    .putString("hit_type", "none");

            Block hitBlock = event.getHitBlock();
            if (hitBlock != null) {
                Location blockLocation = hitBlock.getLocation();
                FunctionExecutor executor = FFUtil.executeFunction()
                        .sender(s -> s
                                .withEntity(projectile)
                                .withLocation(blockLocation))
                        .params(params
                                .putString("hit_type", "block")
                                .putCompound("block_pos", FunctionParameters.ofBlockLocation(blockLocation))
                                .build())
                        .build();
                executor.executeTag(Functions.PROJECTILE_HIT_AT_BLOCK.tagId);
                executor.executeTag(Functions.PROJECTILE_HIT.tagId);
            }

            Entity hitEntity = event.getHitEntity();
            if (hitEntity != null) {
                Location entityLocation = hitEntity.getLocation();
                FunctionExecutor executor = FFUtil.executeFunction()
                        .sender(s -> s
                                .withEntity(projectile)
                                .withLocation(entityLocation))
                        .params(params
                                .putString("hit_type", "entity")
                                .putCompound("entity_pos", FunctionParameters.ofLocation(entityLocation))
                                .putIntArray("entity_uuid", FFUtil.convertUuidToIntArray(hitEntity.getUniqueId()))
                                .build())
                        .build();
                executor.executeTag(Functions.PROJECTILE_HIT_AT_ENTITY.tagId);
                executor.executeTag(Functions.PROJECTILE_HIT.tagId);
            }

        } finally {
            currentEvent = null;
        }
    }

    private final Set<UUID> rightClicked = new HashSet<>();

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        currentEvent = event;
        try {
            if (!EquipmentSlot.HAND.equals(event.getHand()))
                return;

            Player player = event.getPlayer();
            UUID uuid = player.getUniqueId();

            if (Action.RIGHT_CLICK_AIR.equals(event.getAction())) {
                rightClicked.add(uuid);
                getServer().getScheduler().runTask(getPlugin(), () -> rightClicked.remove(uuid));

            } else if (Action.LEFT_CLICK_AIR.equals(event.getAction())) {
                if (rightClicked.contains(uuid)) return;
            }

            FunctionParameters.Builder params = FunctionParameters.builder()
                    .putString("action", event.getAction().name().toLowerCase(Locale.ROOT))
                    .putString("click", event.getAction().isRightClick() ? "right" : "left");
            if (event.getInteractionPoint() != null) {
                params.putCompound("interaction_point", FunctionParameters.ofLocation(event.getInteractionPoint()));
            }

            FFUtil.executeFunction()
                    .sender(s -> s
                            .withEntity(player)
                            .withLocation(player.getLocation()))
                    .params(params.build())
                    .build()
                    .executeTag(Functions.INTERACT.tagId);

        } finally {
            currentEvent = null;
        }
    }


}
