package net.obmc.valheimraids;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import net.obmc.valheimraids.events.RaidEventManager;
import net.obmc.valheimraids.scheduler.RaidScheduler;

public class ValheimRaidsBootstrap implements PluginBootstrap {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private RaidEventManager eventManager;
    private RaidScheduler raidScheduler;

    public ValheimRaidsBootstrap() {
    }

    // not implemented yet, but let's not stop the server loading the plugin
    @Override
    public void bootstrap(BootstrapContext bc) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    public void enable() {
        ValheimRaidsLoader loader = new ValheimRaidsLoader();
        loader.enable();
    }

    public void disable() {
        if (raidScheduler != null) {
            raidScheduler.stop(); // optional
        }
        if (eventManager != null) {
            eventManager.clearAllEvents();
        }
    }
}
