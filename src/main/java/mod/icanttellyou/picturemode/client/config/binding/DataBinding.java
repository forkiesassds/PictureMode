package mod.icanttellyou.picturemode.client.config.binding;

import com.mojang.serialization.DynamicOps;
//~ if <1.20.5 'com.mojang.serialization' -> 'mod.icanttellyou.picturemode.client.config'
import com.mojang.serialization.JavaOps;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

import java.util.function.Consumer;

//? if >=1.21.11
@SuppressWarnings("deprecation")
public record DataBinding<T>(DynamicOps<T> ops, Mutable<T> root, String key, Consumer<T> onSet) {
    public DataBinding(DynamicOps<T> ops, Mutable<T> root, String key) {
        this(ops, root, key, root1 -> {});
    }

    public DataBinding(DynamicOps<T> ops, T root, String key, Consumer<T> onSet) {
        this(ops, new MutableObject<>(root), key, onSet);
    }

    public DataBinding(DynamicOps<T> ops, T root, String key) {
        this(ops, new MutableObject<>(root), key);
    }

    public T getRaw() {
        return ops.get(root.getValue(), key).getOrThrow(/*? <1.20.5 {*/ /*false, error -> {} *//*? }*/);
    }

    @SuppressWarnings("unchecked")
    public <R> R getValue() {
        T source = getRaw();
        return (R) ops.convertTo(JavaOps.INSTANCE, source);
    }

    public void setRaw(T value) {
        root.setValue(ops.set(root.getValue(), key, value));
        onSet.accept(root.getValue());
    }

    public <V> void setValue(V value) {
        T encoded = JavaOps.INSTANCE.convertTo(ops, value);
        setRaw(encoded);
    }
}
