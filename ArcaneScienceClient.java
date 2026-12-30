package com.arcanescience.client;

import com.arcanescience.ArcaneScience;
import com.arcanescience.ModContent;
import com.arcanescience.PsionData;
import com.arcanescience.Spell;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@Mod(value = ArcaneScience.MODID, dist = Dist.CLIENT)
public class ArcaneScienceClient {
    public ArcaneScienceClient(IEventBus modBus) {
        modBus.addListener(this::registerLayers);
    }

    private void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ArcaneScience.MODID, "psions"), this::render);
    }

    /** Psion bar and selected spell, shown while a CAD is in either hand. */
    private void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!mc.player.getMainHandItem().is(ModContent.CAD.get())
                && !mc.player.getOffhandItem().is(ModContent.CAD.get())) return;

        PsionData data = mc.player.getData(ModContent.PSION.get());
        Spell spell = data.selectedSpell();
        int x = 8;
        int y = graphics.guiHeight() - 30;
        graphics.fill(x - 1, y - 1, x + 101, y + 7, 0xAA000000);
        graphics.fill(x, y, x + 100 * data.psions() / data.maxPsions(), y + 6, 0xFF4FD8FF);
        graphics.drawString(mc.font, data.psions() + " / " + data.maxPsions(), x + 106, y - 1, 0xFFFFFF);
        if (spell != null) {
            graphics.drawString(mc.font,
                    Component.translatable(spell.translationKey()).append(" (" + spell.cost + ")"),
                    x, y - 12, 0xFFFFFF);
        }
    }
}
