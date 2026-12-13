package org.dablubcat.etb_mc.world.generator.properties;

import java.util.HashMap;

public abstract class GeneratorProperties<K,V> {
    public HashMap<K,V> map = new HashMap<>();

    public static GeneratorProperties create() {
        return null;
    }

    public abstract GeneratorProperties<K,V> add(K key, V value);
    public abstract V get(K key);
    public abstract GeneratorProperties<K,V> copyFrom(GeneratorProperties<K,V> generatorProperties);

    public final void raiseIfOmits(K key) {
        if (this.map.containsKey(key)) return;
        throw new RuntimeException(String.format("Properties %s is missing %s", this.getClass().toString(), key.toString()));
    }

    public final void raiseIfOmitsAny(K... keys) {
        for (K key : keys) this.raiseIfOmits(key);
    }

    public final boolean isEmpty() {
        return this.map.isEmpty();
    }

    public void init() {}
}
