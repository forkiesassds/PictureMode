package mod.icanttellyou.picturemode.client.config.binding;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

import java.util.function.Consumer;

public record DataBindingFactory<T>(DynamicOps<T> ops, Mutable<T> root, Consumer<T> onSet) {
    public DataBindingFactory(DynamicOps<T> ops, Mutable<T> root) {
        this(ops, root, root1 -> {});
    }

    public DataBindingFactory(DynamicOps<T> ops, T root) {
        this(ops, new MutableObject<>(root));
    }

    public DataBindingFactory(DynamicOps<T> ops, T root, Consumer<T> onSet) {
        this(ops, new MutableObject<>(root), onSet);
    }

    public DataBinding<T> key(String key) {
        return new DataBinding<>(ops, root, key, onSet);
    }

    public DataBindingFactory<T> childFactory(String key) {
        DataBinding<T> childBinding = key(key);
        T child = childBinding.getRaw();
        var map = ops.getMap(child);
        //? if >=1.20.5 {
        if (map.isError()) {
            DataResult.Error<?> error = map.error().orElseThrow();
        //? } else {
        /*if (map.error().isPresent()) {
            DataResult.PartialResult<?> error = map.error().get();
        *///? }
            throw new RuntimeException(error.message());
        }

        return new DataBindingFactory<>(ops, child, childBinding::setRaw);
    }
}
