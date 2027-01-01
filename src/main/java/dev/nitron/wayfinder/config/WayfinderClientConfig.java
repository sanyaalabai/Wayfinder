package dev.nitron.wayfinder.config;

import me.shedaniel.autoconfig.ConfigData;

public class WayfinderClientConfig implements ConfigData {
    public boolean useVeilShaders=true;

    /// FUNCTIONALITY ///
    public static WayfinderClientConfig INSTANCE = new WayfinderClientConfig();
    public void save() {
        WayfinderConfigManager.saveClient(this);
    }
    public static WayfinderClientConfig load() {return WayfinderConfigManager.loadClient();}
}
