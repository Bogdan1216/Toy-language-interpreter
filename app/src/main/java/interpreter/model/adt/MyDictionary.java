package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new HashMap<>();

    @Override
    public boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public V lookup(K key) throws ADTException {
        if (!map.containsKey(key))
            throw new ADTException(
                    "key " + key + " is not defined");
        return map.get(key);
    }

    @Override
    public void put(K key, V value) {
        map.put(key, value);
    }


    /**
     * Updates the value associated with an existing key.
     * Throws ADTException if the key does not exist.
     */
    @Override
    public void update(K key, V value) throws ADTException {
        if (!map.containsKey(key))
            throw new ADTException(
                    "cannot update: key " + key + " is not defined");
        map.put(key, value);
    }


    /**
     * Removes a key-value pair from the dictionary.
     * Throws ADTException if the key does not exist.
     */
    @Override
    public void remove(K key) throws ADTException {
        if (!map.containsKey(key))
            throw new ADTException(
                    "cannot remove: key " + key + " is not defined");
        map.remove(key);
    }


    /**
     * Returns an independent, unmodifiable copy of the dictionary.
     * Allows reading its entries without modifying the internal map.
     */
    @Override
    public Map<K, V> toMap() {
        return Map.copyOf(map);
    }

    @Override
    public String toString() {
        return map.toString();
    }
}
