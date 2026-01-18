package io.boot.fast.common.extension;


import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * @author qq on 2022/2/11
 */
public class JList<T> extends ArrayList<T> {

    public JList() {

    }

    public JList(int initialCapacity) {
        super(initialCapacity);
    }

    public JList(Collection<T> list) {
        super(list);
    }

    public static <TEntity> JList<TEntity> from(TEntity[] array) {
        if (array == null) {
            return new JList<>();
        }
        return new JList<>(Arrays.asList(array));
    }

    public static <TEntity> JList<TEntity> from(Collection<TEntity> collection) {
        if (collection == null) {
            return new JList<>();
        }
        return new JList<>(collection);
    }

    public T firstOrNull(Predicate<T> predicate) {
        if (predicate == null) {
            return this.firstOrNull();
        }
        for (T item : this) {
            if (predicate.test(item)) {
                return item;
            }
        }
        return null;
    }

    public T firstOrNull() {
        if (this.size() == 0) {
            return null;
        }
        return this.get(0);
    }

    public T firstOrElse(T t) {
        return firstOrElse(() -> t);
    }

    public T firstOrElse(Supplier<T> supplier) {
        if (this.size() == 0) {
            return supplier.get();
        }
        return this.get(0);
    }

    public T lastOrNull(Predicate<T> predicate) {
        if (predicate == null) {
            return this.lastOrNull();
        }
        for (int i = this.size() - 1; i >= 0; i--) {
            T item = this.get(i);
            if (predicate.test(item)) {
                return item;
            }
        }
        return null;
    }

    public T lastOrNull() {
        if (this.size() == 0) {
            return null;
        }
        return this.get(this.size() - 1);
    }

    public T lastOrElse(T t) {
        return lastOrElse(() -> t);
    }

    public T lastOrElse(Supplier<T> supplier) {
        if (this.size() == 0) {
            return supplier.get();
        }
        return this.get(this.size() - 1);
    }

    public boolean any(Predicate<T> predicate) {
        for (T item : this) {
            if (predicate.test(item)) {
                return true;
            }
        }
        return false;
    }

    public boolean anyIn(JList<T> list) {
        return this.any(x -> list.any(m -> m.equals(x)));
    }

    public boolean all(Predicate<T> predicate) {
        for (T item : this) {
            if (!predicate.test(item)) {
                return false;
            }
        }
        return true;
    }

    public JList<T> where(Predicate<T> predicate) {
        JList<T> result = new JList<>();
        for (T item : this) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public void each(Consumer<T> consumer) {
        for (T item : this) {
            consumer.accept(item);
        }
    }

    public void each(Consumer2<T, Integer> action) {
        Integer index = 0;
        for (T item : this) {
            action.accept(item, index);
            index++;
        }
    }

    public int removeAll(Predicate<T> predicate) {
        JList<T> result = new JList<>();
        for (T item : this) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        this.removeAll(result);
        return result.size();
    }

    public int count(Predicate<T> predicate) {
        int count = 0;
        for (T item : this) {
            if (predicate.test(item)) {
                count++;
            }
        }
        return count;
    }

    public <TKey> Map<TKey, JList<T>> toGroupedMap(Function<T, TKey> property) {
        Map<TKey, JList<T>> result = new HashMap<>();
        for (T item : this) {
            TKey key = property.apply(item);
            if (result.containsKey(key)) {
                result.get(key).add(item);
            } else {
                JList<T> children = new JList<>();
                children.add(item);
                result.put(key, children);
            }
        }
        return result;
    }

    public <TKey, TValue> Map<TKey, TValue> toMap(Function<T, TKey> keyProperty, Function<T, TValue> valueProperty) {
        Map<TKey, TValue> result = new HashMap<>();
        for (T item : this) {
            TKey key = keyProperty.apply(item);
            TValue value = valueProperty.apply(item);
            result.put(key, value);
        }
        return result;
    }

    public String joinString(CharSequence delimiter, Function<T, String> property) {
        return String.join(delimiter, this.select(property));
    }

    public String joinCsv(Function<T, String> property) {
        return String.join(",", this.select(property));
    }

    public String joinCsvIds(Function<T, Long> property) {
        if (this.size() == 0) {
            return null;
        }
        return "," + String.join(",", this.select(x -> property.apply(x).toString())) + ",";
    }

    public <TKey> JList<Grouping<TKey, T>> toGrouping(Function<T, TKey> property) {
        JList<Grouping<TKey, T>> result = new JList<>();
        for (T item : this) {
            TKey key = property.apply(item);
            Grouping<TKey, T> grouping = result.firstOrNull(x -> Objects.equals(x.getKey(), key));
            if (grouping != null) {
                grouping.getList().add(item);
            } else {
                result.add(new Grouping<>(key, item));
            }
        }
        return result;
    }

    public T[] toArray(Class<T> clazz) {
        T[] copy = (T[]) Array.newInstance(clazz, this.size());
        for (int i = 0; i < this.size(); i++) {
            copy[i] = this.get(i);
        }
        return copy;
    }

    public <TResult> JList<TResult> select(Function<T, TResult> predicate) {
        JList<TResult> result = new JList<>();
        for (T item : this) {
            result.add(predicate.apply(item));
        }
        return result;
    }

    public <TResult> JList<TResult> selectMany(Function<T, Collection<TResult>> predicate) {
        JList<TResult> result = new JList<>();
        for (T item : this) {
            result.addAll(predicate.apply(item));
        }
        return result;
    }

    public <TKey extends Comparable<T>> OrderingJList<T> orderByAsc(Function<T, TKey> property) {
        return new OrderingJList<>(this, property, OrderingJList.OrderBy.ASC);
    }

    public <TKey extends Comparable<T>> OrderingJList<T> orderByDesc(Function<T, TKey> property) {
        return new OrderingJList<>(this, property, OrderingJList.OrderBy.DESC);
    }

    public <TValue> TValue sum(Function<T, TValue> valueProperty, Function2<TValue, TValue, TValue> add) {
        TValue result = null;
        for (T item : this) {
            TValue value = valueProperty.apply(item);
            if (result == null) {
                result = value;
            } else {
                result = add.apply(result, value);
            }
        }
        return result;
    }

    public int sumInt(Function<T, Integer> property) {
        int result = 0;
        for (T item : this) {
            result += property.apply(item);
        }
        return result;
    }

    public long sumLong(Function<T, Long> property) {
        long result = 0L;
        for (T item : this) {
            result += property.apply(item);
        }
        return result;
    }

    public BigDecimal sumDecimal(Function<T, BigDecimal> valueProperty) {
        BigDecimal result = BigDecimal.ZERO;
        for (T item : this) {
            result = result.add(valueProperty.apply(item));
        }
        return result;
    }

    public int avgInt(Function<T, Integer> property) {
        return this.sumInt(property) / this.size();
    }

    public double sumDouble(Function<T, Double> property) {
        double result = 0;
        for (T item : this) {
            result += property.apply(item);
        }
        return result;
    }

    public double avgDouble(Function<T, Double> property) {
        if (this.size() == 0) {
            return 0D;
        }
        return this.sumDouble(property) / this.size();
    }

    public BigDecimal avgDecimal(Function<T, BigDecimal> property, int scale) {
        if (this.size() == 0) {
            return BigDecimal.ZERO;
        }
        return this.sumDecimal(property).divide(new BigDecimal(this.size()), scale, RoundingMode.HALF_UP);
    }

    public float sumFloat(Function<T, Float> property) {
        float result = 0;
        for (T item : this) {
            result += property.apply(item);
        }
        return result;
    }

    public float avgFloat(Function<T, Float> property) {
        if (this.size() == 0) {
            return 0F;
        }
        return this.sumFloat(property) / this.size();
    }

    public JList<T> skip(int count) {
        JList<T> list = new JList<>();
        for (int i = count; i < this.size(); i++) {
            list.add(this.get(i));
        }
        return list;
    }

    public JList<T> take(int count) {
        if (this.size() <= count) {
            return this;
        }
        return new JList<>(this.subList(0, count));
    }

    public <TProperty> JList<T> distinctBy(Function<T, TProperty> function) {
        JList<T> result = new JList<>();
        JList<TProperty> properties = new JList<>();
        for (T item : this) {
            TProperty tProperty = function.apply(item);
            if (!properties.contains(tProperty)) {
                result.add(item);
                properties.add(tProperty);
            }
        }
        return result;
    }

    public <TProperty> boolean duplicate(Function<T, TProperty> function, boolean ignoreNull) {
        JList<TProperty> properties = new JList<>();
        for (T item : this) {
            TProperty propertyValue = function.apply(item);
            if (properties.contains(propertyValue)) {
                if (propertyValue != null) {
                    return true;
                }
                if (!ignoreNull) {
                    return true;
                }
            } else {
                properties.add(propertyValue);
            }
        }
        return false;
    }

    public static class Grouping<TKey, TEntity> {
        private TKey key;
        private JList<TEntity> list;

        public Grouping() {
            list = new JList<>();
        }

        @SafeVarargs
        public Grouping(TKey key, TEntity... items) {
            this();
            this.key = key;
            if (items != null) {
                this.list.addAll(Arrays.asList(items));
            }
        }

        public TKey getKey() {
            return key;
        }

        public void setKey(TKey key) {
            this.key = key;
        }

        public JList<TEntity> getList() {
            return list;
        }

        public void setList(JList<TEntity> list) {
            this.list = list;
        }
    }

}
