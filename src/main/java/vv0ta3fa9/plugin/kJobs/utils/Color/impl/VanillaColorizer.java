package vv0ta3fa9.plugin.kJobs.utils.Color.impl;

import vv0ta3fa9.plugin.kJobs.KJobs;
import vv0ta3fa9.plugin.kJobs.utils.Color.Colorizer;

public class VanillaColorizer implements Colorizer {

    private final KJobs plugin;

    public VanillaColorizer(KJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public String colorize(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        return plugin.getUtils().translateAlternateColorCodes('&', message);
    }
}
