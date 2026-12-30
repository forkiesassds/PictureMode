package mod.icanttellyou.picturemode.client.config;

import mod.icanttellyou.picturemode.services.PictureModeServices;

public class ConfigReference {
    public static final ConfigReference INSTANCE = new ConfigReference();
    private PictureModeClientConfig config =
        PictureModeClientConfig.readConfig(PictureModeServices.PLATFORM.getConfigDir());

    private ConfigReference() {
    }

    public PictureModeClientConfig getConfig() {
        return config;
    }

    protected void updateConfig(PictureModeClientConfig newConfig) {
        config = newConfig;
    }
}
