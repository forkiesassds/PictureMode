package mod.icanttellyou.picturemode.client.config;

//? if >=1.20.5
import com.mojang.serialization.JavaOps;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.CyclingListControllerBuilder;
import mod.icanttellyou.picturemode.PictureMode;
import mod.icanttellyou.picturemode.client.config.binding.DataBinding;
import mod.icanttellyou.picturemode.client.config.binding.DataBindingFactory;
import mod.icanttellyou.picturemode.client.image.format.NativeImageFormats;
import mod.icanttellyou.picturemode.services.PictureModeServices;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

import java.nio.file.Path;

public class ConfigHelper {
    //? if >=1.21.11
    @SuppressWarnings("deprecation")
    public static Screen getConfigScreen(Screen parent, PictureModeClientConfig config) {
        Path configPath = PictureModeServices.PLATFORM.getConfigDir();
        Mutable<Object> data = new MutableObject<>(config.getConfigData());

        //I don't really like this solution, but it's whatever.
        DataBindingFactory<Object> bindingFactory = new DataBindingFactory<Object>(JavaOps.INSTANCE, data);

        DataBinding<Object> buttonInPauseMenu = bindingFactory.key("button_in_pause_menu");
        DataBinding<Object> preserveSettings = bindingFactory.key("preserve_settings");
        DataBindingFactory<Object> format = bindingFactory.childFactory("format");
        DataBinding<Object> formatType = format.key("type");
        ConfigCategory.Builder categoryBuilder = ConfigCategory.createBuilder()
            .name(getConfigText("title"))
            .group(OptionGroup.createBuilder()
                .option(Option.<Boolean>createBuilder()
                    .name(getConfigText("buttonInPauseMenu.name"))
                    .description(OptionDescription.of(getConfigText("buttonInPauseMenu.desc")))
                    .binding(true, buttonInPauseMenu::getValue, buttonInPauseMenu::setValue)
                    .controller(BooleanControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(getConfigText("preserveSettings.name"))
                    .description(OptionDescription.of(getConfigText("preserveSettings.desc")))
                    .binding(false, preserveSettings::getValue, preserveSettings::setValue)
                    .controller(BooleanControllerBuilder::create)
                    .build())
                .option(Option.<String>createBuilder()
                    .name(getConfigText("format.name"))
                    .description(OptionDescription.of(getConfigText("format.desc")))
                    .binding("png", formatType::getValue, formatType::setValue)
                    .controller(opt ->
                        CyclingListControllerBuilder.create(opt).values(NativeImageFormats.FORMATS.keySet())
                            .formatValue(val -> getConfigText("format." + val)))
                    .build())
                .build()
            );

        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
            .title(getConfigText("title"));

        if (config.format() instanceof AbstractGUIOptionsProviderFactory factory) {
            factory.getGUIOptionsProvider().provide(format, builder, categoryBuilder);
        }

        DataBindingFactory<Object> screenshotSettings = bindingFactory.childFactory("screenshot_settings");
        config.screenshotSettings().getGUIOptionsProvider().provide(screenshotSettings, builder, categoryBuilder);

        return builder
            .category(categoryBuilder.build())
            .save(() -> {
                var newConfig = PictureModeClientConfig.loadData(data.getValue());
                newConfig.saveConfig(configPath);

                ConfigReference.INSTANCE.updateConfig(newConfig);
            })
            .build().generateScreen(parent);
    }

    public static Component getConfigText(String text) {
        return Component.translatable(PictureMode.MOD_ID + ".config." + text);
    }

    public static Component getConfigText(String text, Object... keys) {
        return Component.translatable(PictureMode.MOD_ID + ".config." + text, keys);
    }
}
