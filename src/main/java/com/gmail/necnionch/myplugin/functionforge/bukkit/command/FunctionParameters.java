package com.gmail.necnionch.myplugin.functionforge.bukkit.command;

import net.minecraft.nbt.*;
import org.bukkit.Location;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

@SuppressWarnings("unused")
public final class FunctionParameters {

    private final Map<String, Tag> values;

    private FunctionParameters(Map<String, Tag> values) {
        this.values = Map.copyOf(values);
    }

    public static Builder builder() {
        return new Builder();
    }

    public CompoundTag toCompoundTag() {
        CompoundTag tag = new CompoundTag();

        values.forEach(tag::put);

        return tag;
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    public int size() {
        return values.size();
    }


    public static final class Builder {

        private final Map<String, Tag> values = new LinkedHashMap<>();

        private Builder() {
        }

        private Builder put(String key, Tag value) {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(value, "value");

            if (key.isBlank()) {
                throw new IllegalArgumentException("Argument key must not be blank");
            }

            values.put(key, value);
            return this;
        }

        public Builder putString(String key, String value) {
            return put(key, StringTag.valueOf(value));
        }

        public Builder putInt(String key, int value) {
            return put(key, IntTag.valueOf(value));
        }

        public Builder putLong(String key, long value) {
            return put(key, LongTag.valueOf(value));
        }

        public Builder putDouble(String key, double value) {
            return put(key, DoubleTag.valueOf(value));
        }

        public Builder putFloat(String key, float value) {
            return put(key, FloatTag.valueOf(value));
        }

        public Builder putBoolean(String key, boolean value) {
            return put(key, ByteTag.valueOf(value));
        }

        public Builder putShort(String key, short value) {
            return put(key, ShortTag.valueOf(value));
        }

        public Builder putByte(String key, byte value) {
            return put(key, ByteTag.valueOf(value));
        }

        public Builder putTag(String key, Tag value) {
            return put(key, value);
        }

        public Builder putCompound(String key, FunctionParameters value) {
            return put(key, Objects.requireNonNull(value, "value").toCompoundTag());
        }

        // --- NBT専用配列タグ ---

        public Builder putIntArray(String key, int[] values) {
            Objects.requireNonNull(values, "values");
            return put(key, new IntArrayTag(values));
        }

        public Builder putLongArray(String key, long[] values) {
            Objects.requireNonNull(values, "values");
            return put(key, new LongArrayTag(values));
        }

        public Builder putByteArray(String key, byte[] values) {
            Objects.requireNonNull(values, "values");
            return put(key, new ByteArrayTag(values));
        }

        // --- ListTag ベースの配列 / コレクション ---

        public <T> Builder putList(String key, Collection<? extends T> values, Function<? super T, ? extends Tag> elementMapper) {
            Objects.requireNonNull(values, "values");
            Objects.requireNonNull(elementMapper, "elementMapper");

            ListTag listTag = new ListTag();
            for (T element : values) {
                Tag elementTag = Objects.requireNonNull(elementMapper.apply(element), "mapped tag element");
                listTag.add(elementTag);
            }
            return put(key, listTag);
        }

        public <T> Builder putArray(String key, T[] values, Function<? super T, ? extends Tag> elementMapper) {
            Objects.requireNonNull(values, "values");
            Objects.requireNonNull(elementMapper, "elementMapper");

            ListTag listTag = new ListTag();
            for (T element : values) {
                Tag elementTag = Objects.requireNonNull(elementMapper.apply(element), "mapped tag element");
                listTag.add(elementTag);
            }
            return put(key, listTag);
        }

        public Builder putStringList(String key, Collection<String> values) {
            return putList(key, values, StringTag::valueOf);
        }

        public Builder putStringArray(String key, String[] values) {
            return putArray(key, values, StringTag::valueOf);
        }

        public Builder putIntList(String key, Collection<Integer> values) {
            return putList(key, values, IntTag::valueOf);
        }

        public Builder putLongList(String key, Collection<Long> values) {
            return putList(key, values, LongTag::valueOf);
        }

        public Builder putDoubleList(String key, Collection<Double> values) {
            return putList(key, values, DoubleTag::valueOf);
        }

        public Builder putFloatList(String key, Collection<Float> values) {
            return putList(key, values, FloatTag::valueOf);
        }

        public Builder putBooleanList(String key, Collection<Boolean> values) {
            return putList(key, values, ByteTag::valueOf);
        }

        public Builder putCompoundList(String key, Collection<FunctionParameters> values) {
            return putList(key, values, params -> Objects.requireNonNull(params, "params").toCompoundTag());
        }

        public Builder putCompoundArray(String key, FunctionParameters[] values) {
            return putArray(key, values, params -> Objects.requireNonNull(params, "params").toCompoundTag());
        }

        public FunctionParameters build() {
            return new FunctionParameters(values);
        }
    }

    public static FunctionParameters ofLocation(Location location) {
        return builder()
                .putDouble("x", location.getX())
                .putDouble("y", location.getY())
                .putDouble("z", location.getZ())
                .build();
    }

    public static FunctionParameters ofBlockLocation(Location location) {
        return builder()
                .putInt("x", location.getBlockX())
                .putInt("y", location.getBlockY())
                .putInt("z", location.getBlockZ())
                .build();
    }

}