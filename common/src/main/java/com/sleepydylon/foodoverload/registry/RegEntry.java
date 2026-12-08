package com.sleepydylon.foodoverload.registry;

import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/** A registered object, filled in when its registry is populated. */
public final class RegEntry<T> implements Supplier<T> {

    private final Identifier id;
    private T value;

    RegEntry(Identifier id) {
        this.id = id;
    }

    public Identifier id() {
        return this.id;
    }

    @Override
    public T get() {
        if (this.value == null) {
            throw new IllegalStateException("Registry entry " + this.id + " used before registration");
        }
        return this.value;
    }

    void set(T value) {
        this.value = value;
    }
}
