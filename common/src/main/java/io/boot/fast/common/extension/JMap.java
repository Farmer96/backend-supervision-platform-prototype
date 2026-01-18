package io.boot.fast.common.extension;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author qq on 2022/2/15
 */
public class JMap<K, V> extends HashMap<K, V> {

    public JMap() {
        super();
    }

    public JMap(int initialCapacity) {
        super(initialCapacity);
    }

    public JMap(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor);
    }

    public JMap(Map<? extends K, ? extends V> m) {
        super(m);
    }

    public JMap<K, V> put0(K k, V v) {
        return stream(x -> x.put(k, v));
    }

    public JMap<K, V> stream(Consumer<JMap<K, V>> consumer) {
        consumer.accept(this);
        return this;
    }

    public static <K, V> JMap<K, V> singleMap(K k, V v) {
        return new JMap<K, V>(1).put0(k, v);
    }
}
