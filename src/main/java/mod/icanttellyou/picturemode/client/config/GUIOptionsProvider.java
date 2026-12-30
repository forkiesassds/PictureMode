package mod.icanttellyou.picturemode.client.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import mod.icanttellyou.picturemode.client.config.binding.DataBindingFactory;

/**
 * A class for providing GUI options
 *
 * @apiNote This is a class, as to avoid loading YACL at runtime.
 */
public abstract class GUIOptionsProvider {
    /**
     * Provides the config GUI options for the format
     *
     * @param bindingFactory The binding factory for data bindings.
     * @param builder        The config GUI builder instance
     * @param mainCategory   The main category builder instance
     */
    public abstract void provide(
        DataBindingFactory<Object> bindingFactory,
        YetAnotherConfigLib.Builder builder,
        ConfigCategory.Builder mainCategory
    );
}
