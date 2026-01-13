package org.dablubcat.etb_mc.atlas;

import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.util.ModTags;

public class TagAtlas {
    public static class Tool {
        public static final TagKey<Block> NEEDS_STONE_TOOL = BlockTags.NEEDS_STONE_TOOL;
        public static final TagKey<Block> NEEDS_IRON_TOOL = BlockTags.NEEDS_IRON_TOOL;
        public static final TagKey<Block> NEEDS_DIAMOND_TOOL = BlockTags.NEEDS_DIAMOND_TOOL;
        public static final TagKey<Block> NEEDS_NETHERITE_TOOL = TagKey.of(RegistryKeys.BLOCK, new Identifier("fabric", "needs_tool_level_4"));

        public static final TagKey<Block> PICKAXE_MINABLE = BlockTags.PICKAXE_MINEABLE;
        public static final TagKey<Block> AXE_MINABLE = BlockTags.AXE_MINEABLE;
        public static final TagKey<Block> SHOVEL_MINABLE = BlockTags.SHOVEL_MINEABLE;
        public static final TagKey<Block> HOE_MINABLE = BlockTags.HOE_MINEABLE;
    }
}
