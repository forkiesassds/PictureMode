package mod.icanttellyou.picturemode.client.config.binding;

@FunctionalInterface
public interface OnSetValue<T> {
    void onSetValue(T root);
}
