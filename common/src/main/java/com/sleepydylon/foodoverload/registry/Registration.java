package com.sleepydylon.foodoverload.registry;

import com.sleepydylon.foodoverload.Constants;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Loader-neutral deferred registration. Common code declares entries; each loader calls {@link #registerInto}
 * when its registries accept new objects (Fabric: straight away, NeoForge: during RegisterEvent).
 */
public final class Registration {

    /** Registries in the order Fabric fills them. NeoForge fires its own events in its own order. */
    public static final List<ResourceKey<? extends Registry<?>>> ORDER = List.of(
            Registries.BLOCK, Registries.ITEM, Registries.BLOCK_ENTITY_TYPE, Registries.MENU, Registries.CREATIVE_MODE_TAB);

    private static final Map<ResourceKey<? extends Registry<?>>, List<Pending<?>>> PENDING = new LinkedHashMap<>();

    private record Pending<T>(RegEntry<T> entry, Supplier<? extends T> factory) {
    }

    private Registration() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    public static <T, R extends T> RegEntry<R> register(ResourceKey<? extends Registry<T>> registry, String name, Supplier<R> factory) {
        RegEntry<R> entry = new RegEntry<>(id(name));
        PENDING.computeIfAbsent(registry, k -> new ArrayList<>()).add(new Pending<>(entry, factory));
        return entry;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerInto(ResourceKey<? extends Registry<?>> registry, BiConsumer<Identifier, Object> sink) {
        for (Pending pending : PENDING.getOrDefault(registry, List.of())) {
            Object value = pending.factory().get();
            sink.accept(pending.entry().id(), value);
            pending.entry().set(value);
        }
    }
}
