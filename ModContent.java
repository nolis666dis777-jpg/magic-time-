package com.arcanescience;

import com.arcanescience.item.CadItem;
import com.arcanescience.item.PsionShardItem;
import com.arcanescience.item.ThesisItem;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ArcaneScience.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArcaneScience.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArcaneScience.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ArcaneScience.MODID);

    public static final DeferredBlock<DropExperienceBlock> PSION_CRYSTAL_ORE = BLOCKS.register("psion_crystal_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .lightLevel(state -> 7)));

    static {
        ITEMS.registerSimpleBlockItem(PSION_CRYSTAL_ORE);
    }

    public static final DeferredItem<PsionShardItem> PSION_SHARD =
            ITEMS.register("psion_shard", () -> new PsionShardItem(new Item.Properties()));
    public static final DeferredItem<CadItem> CAD =
            ITEMS.register("cad", () -> new CadItem(new Item.Properties().stacksTo(1)));

    public static final Map<Discipline, DeferredItem<ThesisItem>> THESES = new EnumMap<>(Discipline.class);

    static {
        for (Discipline d : Discipline.values()) {
            THESES.put(d, ITEMS.register("thesis_" + d.id(),
                    () -> new ThesisItem(d, new Item.Properties().stacksTo(1))));
        }
    }

    public static final Supplier<AttachmentType<PsionData>> PSION = ATTACHMENTS.register("psion",
            () -> AttachmentType.builder(() -> new PsionData()).serialize(PsionData.CODEC).copyOnDeath().build());

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + ArcaneScience.MODID))
                .icon(() -> CAD.get().getDefaultInstance())
                .displayItems((params, output) -> ITEMS.getEntries().forEach(e -> output.accept(e.get())))
                .build());
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
        ATTACHMENTS.register(modBus);
    }
}
