package com.gmail.necnionch.myplugin.functionforge.bukkit.feature;

import com.gmail.necnionch.myplugin.functionforge.bukkit.command.FFCommandSourceStack;
import com.gmail.necnionch.myplugin.functionforge.bukkit.command.argument.FunctionArgument;
import com.gmail.necnionch.myplugin.functionforge.bukkit.util.FFUtil;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.resources.Identifier;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.util.Vector;
import org.bukkit.util.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.*;

public class PlayerRespawnFeature extends Feature implements Listener {

    public static final String SCORE_NAME = "ff_respawn_remaining";
    public static final Component SCORE_DISPLAY_NAME = Component.text().append(Component.text("FF:", NamedTextColor.DARK_AQUA)).append(Component.text("RespawnRemaining")).build();
    private final Set<Player> spectators = Sets.newHashSet();
    private final Map<Player, RespawnPlayer> settings = Maps.newHashMap();
    private final Map<Player, BukkitTask> spectatorsTimer = Maps.newHashMap();

    public PlayerRespawnFeature(PluginMeta owner) {
        super(owner, "player_respawn");
    }

    @Override
    public void onEnable() {
        super.onEnable();
        getTimerObjectiveOrCreate();
    }

    private Optional<Objective> getTimerObjective() {
        Scoreboard sb = getServer().getScoreboardManager().getMainScoreboard();
        return Optional.ofNullable(sb.getObjective(SCORE_NAME));
    }

    private Objective getTimerObjectiveOrCreate() {
        Scoreboard sb = getServer().getScoreboardManager().getMainScoreboard();
        return getTimerObjective().orElseGet(() -> sb.registerNewObjective(SCORE_NAME, Criteria.DUMMY, SCORE_DISPLAY_NAME));
    }


    @Override
    public void registerCommands(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.literal("respawn")
                .then(Commands.literal("set")
                        .then(Commands.argument("players", ArgumentTypes.players())
                                .then(Commands.argument("respawnSeconds", IntegerArgumentType.integer(1))
                                        .executes(c -> executeSet(c, false))
                                        .then(FunctionArgument.argument("timerFunction")
                                                .executes(c -> executeSet(c, true))
                                        )
                                )
                        )
                )
                .then(Commands.literal("remove")
                        .then(Commands.argument("players", ArgumentTypes.players())
                                .executes(this::executeRemove)
                        )
                )
                .then(Commands.literal("start")
                        .then(Commands.argument("players", ArgumentTypes.players())
                                .executes(c -> executeStart(c, false, false))
                                .then(Commands.argument("respawnSeconds", IntegerArgumentType.integer())
                                        .executes(c -> executeStart(c, true, false))
                                        .then(FunctionArgument.argument("timerFunction")
                                                .executes(c -> executeStart(c, true, true))
                                        )
                                )
                        )
                )
                .then(Commands.literal("stop")
                        .then(Commands.argument("players", ArgumentTypes.players())
                                .executes(c -> executeStop(c, false))
                                .then(FunctionArgument.argument("timerFunction")
                                        .executes(c -> executeStop(c, true))
                                )
                        )
                )
        );
    }

    private int executeSet(CommandContext<CommandSourceStack> context, boolean hasTimerFunction) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Player> players = context.getArgument("players", PlayerSelectorArgumentResolver.class).resolve(context.getSource());
        int delay = IntegerArgumentType.getInteger(context, "respawnSeconds");
        Identifier timerFunction = hasTimerFunction ? FunctionArgument.getIdentifier(context, "timerFunction") : null;

        players.forEach(p -> settings.put(p, new RespawnPlayer(p, delay, timerFunction)));

        if (!players.isEmpty()) {
            source.sendSuccess(Component.text("対象のプレイヤーのリスポーンスクリーンを設定しました"));
        }
        return players.size();
    }

    private int executeRemove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());
        List<Player> players = context.getArgument("players", PlayerSelectorArgumentResolver.class).resolve(context.getSource());

        settings.keySet().removeIf(players::contains);
        if (!players.isEmpty()) {
            source.sendSuccess(Component.text("対象のプレイヤーのリスポーンスクリーン設定を解除しました"));
        }

        return players.size();
    }

    private int executeStart(CommandContext<CommandSourceStack> context, boolean hasRespawnSeconds, boolean hasTimerFunction) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Player> players = new ArrayList<>(context.getArgument("players", PlayerSelectorArgumentResolver.class).resolve(context.getSource()));
        int delay = hasRespawnSeconds ? IntegerArgumentType.getInteger(context, "respawnSeconds") : -1;
        Identifier timerFunction = hasTimerFunction ? FunctionArgument.getIdentifier(context, "timerFunction") : null;

        players.removeIf(spectators::contains);
        players.forEach(p -> {
            RespawnPlayer setting = settings.get(p);
            setting = new RespawnPlayer(
                    p,
                    (delay != -1) ? delay : ((setting != null) ? setting.getDelay() : 10),
                    (timerFunction == null && setting != null) ? setting.getTimerFunction() : timerFunction
            );
            settings.put(p, setting);
            startRespawnScreen(setting);
        });

        if (!players.isEmpty()) {
            source.sendSuccess(Component.text(
                    "対象のプレイヤーのリスポーンスクリーンを開始しました"
            ));
        }
        return players.size();
    }

    private int executeStop(CommandContext<CommandSourceStack> context, boolean hasTimerFunction) throws CommandSyntaxException {
        FFCommandSourceStack source = FFCommandSourceStack.of(context.getSource());

        List<Player> players = new ArrayList<>(context.getArgument("players", PlayerSelectorArgumentResolver.class).resolve(context.getSource()));
        Identifier timerFunction = hasTimerFunction ? FunctionArgument.getIdentifier(context, "timerFunction") : null;

        for (Iterator<Player> it = players.iterator(); it.hasNext(); ) {
            Player player = it.next();
            player.spigot().respawn();

            if (spectators.contains(player)) {
                RespawnPlayer setting = settings.get(player);

                if (setting == null) {
                    setting = new RespawnPlayer(player, 0, timerFunction);
                } else if (timerFunction != null) {
                    setting.setTimerFunction(timerFunction);
                }
                stopRespawnScreen(setting);

            } else {
                it.remove();
            }
        }

        if (!players.isEmpty()) {
            source.sendSuccess(Component.text("対象のプレイヤーのリスポーンスクリーンを停止しました"));
        }
        return players.size();
    }

    public void startRespawnScreen(RespawnPlayer respawn) {
        Player player = respawn.getPlayer();

        Bukkit.getOnlinePlayers().forEach(p -> p.hidePlayer(getPlugin(), player));

        player.getWorld().getEntitiesByClass(Mob.class).forEach(e -> {
            if (player.equals(e.getTarget()))
                e.setTarget(null);
        });

        spectators.add(player);
        respawn.savePlayerState(true);

        Score score = updateTimerScore(player, Math.max(1, respawn.getDelay()));
        respawn.executeFunction();

        spectatorsTimer.put(player, getServer().getScheduler().runTaskTimer(getPlugin(), () -> {
            int rem = score.getScore() - 1;
            score.setScore(rem);

            if (rem <= 0) {
                stopRespawnScreen(respawn);
                return;
            }

            respawn.executeFunction();

        }, 20, 20));
    }

    public void stopRespawnScreen(RespawnPlayer respawn) {
        Player player = respawn.getPlayer();
        spectators.remove(player);
        respawn.restorePlayerState();
        player.setFallDistance(0);

        Optional.ofNullable(spectatorsTimer.remove(player))
                .ifPresent(BukkitTask::cancel);

        updateTimerScore(player, 0);
        respawn.executeFunction();

        resetTimerScore(player);

        Bukkit.getOnlinePlayers().forEach(p -> p.showPlayer(getPlugin(), player));
    }

    public void stopRespawnScreen(Player player) {
        Optional.ofNullable(settings.remove(player)).ifPresent(this::stopRespawnScreen);
    }

    public Score updateTimerScore(Player player, int value) {
        Score score = getTimerObjectiveOrCreate().getScore(player);
        score.setScore(value);
        return score;
    }

    public void resetTimerScore(Player player) {
        getTimerObjective().ifPresent(objective -> objective.getScore(player).resetScore());
    }


    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoin(PlayerJoinEvent event) {
        spectators.forEach(p -> event.getPlayer().hidePlayer(getPlugin(), p));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerQuit(PlayerQuitEvent event) {
        stopRespawnScreen(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        // スペクテイタで死んだらそれはおかしい。
        if (!spectators.remove(event.getEntity())) {
            RespawnPlayer respawn = settings.get(event.getEntity());
            if (respawn != null)
                startRespawnScreen(respawn);
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (spectators.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        if (spectators.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (spectators.contains(event.getPlayer())) {
            switch (event.getCause()) {
                case COMMAND:
                case PLUGIN:
                case SPECTATE:
                    break;
                default:
                    event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if (spectators.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupItem(EntityPickupItemEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player && spectators.contains(((Player) entity))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupArrow(PlayerPickupArrowEvent event) {
        if (spectators.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        stopRespawnScreen(event.getPlayer());
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (spectators.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (spectators.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onItemSwap(PlayerSwapHandItemsEvent event) {
        if (spectators.contains(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Player player) {
            if (spectators.contains(player)) {
                player.setFireTicks(0);
                event.setCancelled(true);
            } else if (player.getHealth() - event.getFinalDamage() <= 0 && settings.containsKey(player)) {
                event.setCancelled(true);
                player.setVelocity(new Vector());
                player.setHealth(Objects.requireNonNull(player.getAttribute(Attribute.MAX_HEALTH)).getValue());
                player.setFoodLevel(20);
                player.getActivePotionEffects().forEach(eff -> player.removePotionEffect(eff.getType()));
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_DEATH, SoundCategory.PLAYERS, 1, 1);
                startRespawnScreen(settings.get(entity));
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityAttack(EntityDamageByEntityEvent event) {
        Entity entity = event.getDamager();
        if (entity instanceof Player && spectators.contains(entity)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityTarget(EntityTargetEvent event) {
        Entity entity = event.getTarget();
        if (entity instanceof Player && spectators.contains(entity)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockCanBuild(BlockCanBuildEvent event) {
        if (event.isBuildable()) return;

        Block block = event.getBlock();
        if (!block.getType().isAir()) return;

        World world = block.getWorld();
        Location loc = block.getLocation();

        // 配置予定ブロックの衝突形状
        VoxelShape shape = event.getBlockData().getCollisionShape(loc);

        // 衝突形状がない場合は従来どおり配置を許可
        if (shape.getBoundingBoxes().isEmpty()) {
            event.setBuildable(true);
            return;
        }

        boolean ignoredSpectator = false;

        for (Entity e : world.getNearbyEntities(block.getBoundingBox())) {
            if (!(e instanceof LivingEntity)) continue;

            if (e instanceof Player && spectators.contains(e)) {
                ignoredSpectator = true;
                continue;
            }

            if (shape.overlaps(e.getBoundingBox())) {
                return;
            }
        }

        if (ignoredSpectator) {
            event.setBuildable(true);
        }
    }

    public static class RespawnPlayer {

        private final Player player;
        private final int delay;
        private @Nullable Identifier timerFunction;
        private GameMode gameMode;
        private boolean flying;
        private boolean allowFlight;
        private boolean canPickupItems;
        private boolean collidable;
        private @Nullable Collection<PotionEffect> activePotionEffects;

        public RespawnPlayer(Player player, int delay, @Nullable Identifier timerFunction) {
            this.player = player;
            this.delay = delay;
            this.timerFunction = timerFunction;
        }

        public void savePlayerState(boolean specSet) {
            gameMode = player.getGameMode();
            allowFlight = player.getAllowFlight();
            flying = player.isFlying();
            canPickupItems = player.getCanPickupItems();
            collidable = player.isCollidable();
            activePotionEffects = player.getActivePotionEffects();

            if (specSet) {
                player.setGameMode(GameMode.SURVIVAL);
                player.setAllowFlight(true);
                player.setFlying(true);
                player.setCanPickupItems(false);
                player.setCollidable(false);
                player.setFireTicks(0);
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
            }
        }

        public void restorePlayerState() {
            Optional.ofNullable(gameMode).ifPresent(player::setGameMode);
            player.setAllowFlight(allowFlight);
            player.setFlying(flying);
            player.setCanPickupItems(canPickupItems);
            player.setCollidable(collidable);
            player.setFireTicks(0);
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
            Optional.ofNullable(activePotionEffects).ifPresent(player::addPotionEffects);
        }


        public Player getPlayer() {
            return player;
        }

        public int getDelay() {
            return delay;
        }

        public @Nullable Identifier getTimerFunction() {
            return timerFunction;
        }

        public void setTimerFunction(@Nullable Identifier timerFunction) {
            this.timerFunction = timerFunction;
        }

        public void executeFunction() {
            if (timerFunction == null)
                return;
            FFUtil.executeFunction(player, timerFunction);
        }

    }
}
