package net.flectone.pulse.addon.plugin;

import net.flectone.pulse.FlectonePulse;
import net.flectone.pulse.FlectonePulseAPI;
import net.flectone.pulse.platform.registry.AddonRegistry;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class ExamplePlugin extends JavaPlugin {

    private PluginAddon addon;

    @Override
    public void onEnable() {
        if (!Bukkit.getPluginManager().isPluginEnabled("FlectonePulse")) return;

        FlectonePulse flectonePulse = FlectonePulseAPI.getInstance();
        if (flectonePulse == null || !flectonePulse.isReady()) return;

        addon = new PluginAddon(this);
        flectonePulse.get(AddonRegistry.class).register(addon);
    }

    @Override
    public void onDisable() {
        if (addon == null) return;

        FlectonePulse flectonePulse = FlectonePulseAPI.getInstance();
        if (flectonePulse != null && flectonePulse.isReady()) {
            flectonePulse.get(AddonRegistry.class).unregister(addon);
        }

        addon = null;
    }

}
