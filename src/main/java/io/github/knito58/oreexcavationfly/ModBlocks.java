package io.github.knito58.oreexcavationfly;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Set;

public final class ModBlocks {
    private ModBlocks() {}

    public static DrillBlock DRILL;
    public static BlockEntityType<DrillBlockEntity> DRILL_BE;
    public static ProspectorStoneBlock PROSPECTOR_STONE;
    public static BlockEntityType<ProspectorStoneBlockEntity> PROSPECTOR_STONE_BE;
    /** The Vein Finder tiers, lowest first: Copper, Iron, Brass, Diamond, Netherite. The Iron one keeps the old id. */
    public static Item VEIN_FINDER;
    public static java.util.List<Item> FINDERS;
    /** Ticks of scanning left from the coal burning in a Vein Finder. */
    public static final DataComponentType<Integer> FINDER_FUEL = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE, id("fuel"),
        DataComponentType.<Integer>builder().persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    /** Netherite finder range setting: 0 = full range, 1 = half, 2 = quarter. */
    public static final DataComponentType<Integer> FINDER_RANGE = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE, id("range"),
        DataComponentType.<Integer>builder().persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    /** Vein chunks stored in a Prospector Stone; carried by the item so the stone keeps its data when mined. */
    public static final DataComponentType<java.util.List<Long>> STONE_VEINS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE, id("veins"),
        DataComponentType.<java.util.List<Long>>builder().persistent(com.mojang.serialization.Codec.LONG.listOf())
            .networkSynchronized(ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list())).build());

    /** Name of the player who first placed a Prospector Stone; stays on the stone and its item for good. */
    public static final DataComponentType<String> STONE_OWNER = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE, id("owner"),
        DataComponentType.<String>builder().persistent(com.mojang.serialization.Codec.STRING)
            .networkSynchronized(ByteBufCodecs.STRING_UTF8).build());

    /** Names of the players who synced with a Prospector Stone, oldest first. */
    public static final DataComponentType<java.util.List<String>> STONE_CONTRIBUTORS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE, id("contributors"),
        DataComponentType.<java.util.List<String>>builder().persistent(com.mojang.serialization.Codec.STRING.listOf())
            .networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())).build());

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(OreExcavationFly.MOD_ID, path);
    }

    private static Item finder(String name, int tier) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new VeinFinderItem(tier, new Item.Properties().setId(key).stacksTo(1)));
    }

    public static void register() {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id("drill"));
        DRILL = Registry.register(
            BuiltInRegistries.BLOCK, blockKey,
            new DrillBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).setId(blockKey))
        );
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id("drill"));
        Registry.register(
            BuiltInRegistries.ITEM, itemKey,
            new BlockItem(DRILL, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix())
        );
        ResourceKey<Block> stoneKey = ResourceKey.create(Registries.BLOCK, id("prospector_stone"));
        PROSPECTOR_STONE = Registry.register(BuiltInRegistries.BLOCK, stoneKey,
            new ProspectorStoneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).setId(stoneKey)));
        ResourceKey<Item> stoneItemKey = ResourceKey.create(Registries.ITEM, id("prospector_stone"));
        Registry.register(BuiltInRegistries.ITEM, stoneItemKey,
            new ProspectorStoneItem(PROSPECTOR_STONE, new Item.Properties().setId(stoneItemKey).useBlockDescriptionPrefix()));
        PROSPECTOR_STONE_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("prospector_stone"),
            new BlockEntityType<>(ProspectorStoneBlockEntity::new, Set.of(PROSPECTOR_STONE)));
        Item copper = finder("copper_vein_finder", 0);
        VEIN_FINDER = finder("vein_finder", 1);
        FINDERS = java.util.List.of(copper, VEIN_FINDER, finder("brass_vein_finder", 2), finder("diamond_vein_finder", 3), finder("netherite_vein_finder", 4));
        DRILL_BE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, id("drill"),
            new BlockEntityType<>(DrillBlockEntity::new, Set.of(DRILL))
        );
    }
}
