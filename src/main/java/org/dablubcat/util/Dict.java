package org.dablubcat.util;

import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Enumeration;

public class Dict<K, V> extends Dictionary<K, V> {
    private ArrayList<K> keys = new ArrayList<>();
    private ArrayList<V> values = new ArrayList<>();

    public Dict() {}

    @Override
    public int size() {
        return keys.size();
    }

    @Override
    public boolean isEmpty() {
        return keys.isEmpty();
    }

    @Override
    public Enumeration<K> keys() {
        return null;
    }

    @Override
    public Enumeration<V> elements() {
        return null;
    }

    @Override
    public V get(Object key) {
        return this.values.get(this.keys.indexOf(key));
    }

    @Override
    public V put(K key, V value) {
        if (this.keys.contains(key)) {
            return this.values.set(this.keys.indexOf(key), value);
        } else {
            this.keys.add(key);
            this.values.add(value);
            return value;
        }

    }

    @Override
    public V remove(Object key) {
        V value = this.values.remove(this.keys.indexOf(key));
        this.keys.remove(key);
        return value;
    }
}
