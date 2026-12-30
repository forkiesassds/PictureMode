package mod.icanttellyou.picturemode.client.config.binding;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

public record DataBinding<T>(DynamicOps<T> ops, Mutable<T> root, String key, OnSetValue<T> onSet) {
    public DataBinding(DynamicOps<T> ops, Mutable<T> root, String key) {
        this(ops, root, key, root1 -> {});
    }

    public DataBinding(DynamicOps<T> ops, T root, String key, OnSetValue<T> onSet) {
        this(ops, new MutableObject<>(root), key, onSet);
    }

    public DataBinding(DynamicOps<T> ops, T root, String key) {
        this(ops, new MutableObject<>(root), key);
    }

    public T getRaw() {
        return ops.get(root.get(), key).getOrThrow();
    }

    @SuppressWarnings("unchecked")
    public <R> R getValue() {
        T source = getRaw();
        return (R) ops.convertTo(JavaOps.INSTANCE, source);
    }

    public void setRaw(T value) {
        root.setValue(ops.set(root.get(), key, value));
        onSet.onSetValue(root.get());
    }

    public <V> void setValue(V value) {
        T encoded = JavaOps.INSTANCE.convertTo(ops, value);
        setRaw(encoded);
    }
}
