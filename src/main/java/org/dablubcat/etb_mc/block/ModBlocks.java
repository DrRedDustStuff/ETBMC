package org.dablubcat.etb_mc.block;

import net.minecraft.block.*;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.custom.*;
import org.dablubcat.etb_mc.sound.ModSounds;
import org.dablubcat.etb_mc.sound.SoundSettings;
import org.dablubcat.util.TimeTick;

public final class ModBlocks {
    private static final Item.Settings ITEM_SETTINGS = new Item.Settings();
    public static class Settings {
        public static final AbstractBlock.Settings BACKROOMS_WOODEN_BLOCK = AbstractBlock.Settings.create()
                .sounds(Blocks.OAK_PLANKS.getDefaultState().getSoundGroup())
                .strength(2.0F, 3.0F)
                .mapColor(MapColor.PALE_YELLOW)
                .requiresTool();
        public static final AbstractBlock.Settings BACKROOMS_STONE_BLOCK = AbstractBlock.Settings.create()
                .sounds(Blocks.SMOOTH_STONE.getDefaultState().getSoundGroup())
                .strength(4f, 6f)
                .mapColor(MapColor.PALE_YELLOW)
                .requiresTool();
        public static final AbstractBlock.Settings LIGHT_BLOCK = AbstractBlock.Settings.create()
                .sounds(Blocks.SMOOTH_STONE.getDefaultState().getSoundGroup())
                .strength(2F, 3F)
                .mapColor(MapColor.PALE_YELLOW)
                .requiresTool()
                .luminance(state -> 15);
        public static AbstractBlock.Settings copy(AbstractBlock of) {
            return AbstractBlock.Settings.copy(of);
        }
    }


    public static final Block BACKROOMS_WALL = registerBlock("backrooms_wall", new BackroomsWallBlock(Settings.BACKROOMS_WOODEN_BLOCK));

    public static final Block BACKROOMS_CARPET = registerBlock("backrooms_carpet", new BackroomsBlock(
            AbstractBlock.Settings.create()
                    .sounds(Blocks.WHITE_WOOL.getDefaultState().getSoundGroup())
                    .strength(1f)
                    .mapColor(MapColor.PALE_YELLOW)
    ));
    public static final Block BACKROOMS_PITFALLS = registerBlock("backrooms_pitfalls", new BackroomsPitfallsBlock(AbstractBlock.Settings.copy(BACKROOMS_CARPET)));

    public static final Block BACKROOMS_CEILING_TILE = registerBlock("backrooms_ceiling_tile", new BackroomsBlock(Settings.BACKROOMS_STONE_BLOCK));
    public static final Block BACKROOMS_CEILING_LIGHT = registerBlock("backrooms_ceiling_light", new NoiseBlock(ModSounds.BACKROOMS_LIGHT_NOISE, TimeTick.create().ticks(10), SoundSettings.create().volume(0.05f), Settings.LIGHT_BLOCK));

    public static final Block BLUE_TAPE = registerBlock("blue_tape", new Block(
            AbstractBlock.Settings.create()
                    .mapColor(MapColor.LIGHT_BLUE)
                    .instrument(NoteBlockInstrument.GUITAR)
                    .strength(0.8F)
                    .sounds(BlockSoundGroup.WOOL)
    ));

    public static final Block POOLROOMS_TILES = registerBlock("poolrooms_tiles", new BackroomsBlock(Settings.BACKROOMS_STONE_BLOCK));

    public static final Block NOCLIP_BLOCK = registerBlock("noclip_block", new NoclipBlock(Settings.copy(BACKROOMS_CEILING_TILE).noCollision()));

    public static void register() {
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, ETBMC.getId(name), block);
    }

    private static Item registerBlockItem(String name, Block block) {
        return Registry.register(Registries.ITEM, ETBMC.getId(name),
                new BlockItem(block, ITEM_SETTINGS));
    }
}
