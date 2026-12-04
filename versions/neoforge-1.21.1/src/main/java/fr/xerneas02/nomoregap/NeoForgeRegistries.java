package fr.xerneas02.nomoregap;

import fr.xerneas02.nomoregap.block.CompositeBlock;
import fr.xerneas02.nomoregap.block.CompositeProxyBlock;
import fr.xerneas02.nomoregap.block.entity.CompositeBlockEntity;
import fr.xerneas02.nomoregap.block.entity.CompositeProxyBlockEntity;
import fr.xerneas02.nomoregap.registry.ModBlockEntities;
import fr.xerneas02.nomoregap.registry.ModBlocks;
import fr.xerneas02.nomoregap.registry.ModItems;
import fr.xerneas02.nomoregap.worldgen.SnowyVegetationFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Set;

public final class NeoForgeRegistries {
    private NeoForgeRegistries() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            ModBlocks.COMPOSITE = new CompositeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                    .sound(SoundType.EMPTY).noOcclusion().noLootTable()
                    .lightLevel(state -> state.getValue(CompositeBlock.LAVA) ? 15 : state.getValue(CompositeBlock.LIT) ? 14 : 0));
            helper.register(NoMoreGap.id("composite"), ModBlocks.COMPOSITE);
            ModBlocks.COMPOSITE_PROXY = new CompositeProxyBlock(BlockBehaviour.Properties.of()
                    .strength(-1, 3_600_000).sound(SoundType.EMPTY).noOcclusion().noLootTable());
            helper.register(NoMoreGap.id("composite_proxy"), ModBlocks.COMPOSITE_PROXY);
        });
        event.register(Registries.ITEM, helper -> {
            ModItems.COMPOSITE = new BlockItem(ModBlocks.COMPOSITE, new Item.Properties());
            helper.register(NoMoreGap.id("composite"), ModItems.COMPOSITE);
        });
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
            ModBlockEntities.COMPOSITE = new BlockEntityType<>(CompositeBlockEntity::new, Set.of(ModBlocks.COMPOSITE), null);
            helper.register(NoMoreGap.id("composite"), ModBlockEntities.COMPOSITE);
            ModBlockEntities.COMPOSITE_PROXY = new BlockEntityType<>(CompositeProxyBlockEntity::new, Set.of(ModBlocks.COMPOSITE_PROXY), null);
            helper.register(NoMoreGap.id("composite_proxy"), ModBlockEntities.COMPOSITE_PROXY);
        });
        event.register(Registries.FEATURE, helper ->
                helper.register(NoMoreGap.id("snowy_vegetation"), SnowyVegetationFeature.INSTANCE));
    }
}
