package com.arcanescience;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(ArcaneScience.MODID)
public class ArcaneScience {
    public static final String MODID = "arcanescience";

    public ArcaneScience(IEventBus modBus) {
        ModContent.register(modBus);
        modBus.addListener(Network::register);
        NeoForge.EVENT_BUS.addListener(ModEvents::onWakeUp);
        NeoForge.EVENT_BUS.addListener(ModEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ModEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(ModEvents::onRespawn);
        NeoForge.EVENT_BUS.addListener(ModEvents::onChangeDimension);
    }
}
