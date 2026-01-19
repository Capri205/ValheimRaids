package net.obmc.valheimraids;

import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ValheimRaids extends JavaPlugin {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    public static ValheimRaids instance;

	private static final String PLUGINNAME = "ValheimRaids";

    private ValheimRaidsBootstrap bootstrap;

    public ValheimRaids() {
        instance = this;
    }

    @Override
    public void onEnable() {
        this.bootstrap = new ValheimRaidsBootstrap();
        bootstrap.enable();
        log.info("Plugin Version {} activated!", this.getPluginMeta().getVersion());
    }

    @Override
	public void onDisable() {
        if (bootstrap != null) {
            bootstrap.disable();
        }
	}

    public static ValheimRaids getInstance() {
        return instance;
    }

    // consistent messaging
	public String getPluginName() {
		return PLUGINNAME;
	}
}
