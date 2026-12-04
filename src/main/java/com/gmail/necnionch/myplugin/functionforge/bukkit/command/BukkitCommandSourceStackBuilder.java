package com.gmail.necnionch.myplugin.functionforge.bukkit.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;

import java.util.Objects;

/**
 * Builder for NMS CommandSourceStack using Bukkit API objects.
 */
public class BukkitCommandSourceStackBuilder {

    private CommandSourceStack source;

    private BukkitCommandSourceStackBuilder(CommandSourceStack source) {
        this.source = Objects.requireNonNull(source, "source");
    }

    public static BukkitCommandSourceStackBuilder of(CommandSourceStack source) {
        return new BukkitCommandSourceStackBuilder(source);
    }

    // --------------------------------------------------
    // Location
    // --------------------------------------------------

    public BukkitCommandSourceStackBuilder withLocation(Location location) {
        Objects.requireNonNull(location, "location");

        if (location.getWorld() == null) {
            throw new IllegalArgumentException("Location world cannot be null");
        }

        return withWorld(location.getWorld())
                .withPosition(location.toVector())
                .withRotation(location.getYaw(), location.getPitch());
    }

    // --------------------------------------------------
    // Position
    // --------------------------------------------------

    public BukkitCommandSourceStackBuilder withPosition(Vector position) {
        Objects.requireNonNull(position, "position");

        source = source.withPosition(new Vec3(
                position.getX(),
                position.getY(),
                position.getZ()
        ));

        return this;
    }

    public BukkitCommandSourceStackBuilder withPosition(Location location) {
        return withPosition(location.toVector());
    }

    public BukkitCommandSourceStackBuilder withPosition(
            double x,
            double y,
            double z) {

        source = source.withPosition(new Vec3(x, y, z));
        return this;
    }

    // --------------------------------------------------
    // Rotation
    // --------------------------------------------------

    public BukkitCommandSourceStackBuilder withRotation(float yaw, float pitch) {
        source = source.withRotation(new Vec2(pitch, yaw));
        return this;
    }

    // --------------------------------------------------
    // World
    // --------------------------------------------------

    public BukkitCommandSourceStackBuilder withWorld(World world) {
        Objects.requireNonNull(world, "world");

        source = source.withLevel(((CraftWorld) world).getHandle());
        return this;
    }

    // --------------------------------------------------
    // Entity
    // --------------------------------------------------

    public BukkitCommandSourceStackBuilder withEntity(Entity entity) {
        Objects.requireNonNull(entity, "entity");

        source = source.withEntity(((CraftEntity) entity).getHandle());
        return this;
    }

    // --------------------------------------------------
    // Facing
    // --------------------------------------------------

    public BukkitCommandSourceStackBuilder facing(Location location) {
        Objects.requireNonNull(location, "location");

        source = source.facing(new Vec3(
                location.getX(),
                location.getY(),
                location.getZ()
        ));

        return this;
    }

    public BukkitCommandSourceStackBuilder facing(Entity entity) {
        return facing(entity, EntityAnchorArgument.Anchor.FEET);
    }

    public BukkitCommandSourceStackBuilder facing(
            Entity entity,
            EntityAnchorArgument.Anchor anchor) {

        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(anchor, "anchor");

        source = source.facing(
                ((CraftEntity) entity).getHandle(),
                anchor
        );

        return this;
    }

    // --------------------------------------------------
    // Build
    // --------------------------------------------------

    public CommandSourceStack build() {
        return source;
    }

}
