package org.dablubcat.etb_mc.world.generator;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.random.Random;
import org.apache.logging.log4j.core.jmx.Server;
import org.dablubcat.etb_mc.ETBMC;
import org.joml.Vector2i;

import java.util.Optional;
import java.util.ResourceBundle;

public final class Generate {
    public static void block(ServerWorld world,int x,int y,int z, BlockState state) {
        BlockPos pos = new BlockPos(x,y,z);

        boolean result = world.setBlockState(
                pos,
                state,
                Block.NOTIFY_LISTENERS
        );

        // ETBMC.LOGGER.info("setBlockState {} at {} -> {}", state, pos, result);
    }


    public static void line(ServerWorld world,int x, int y, int z, boolean dir, int length, BlockState state) {
        if (dir) {
            for (int px = x; px < x+length; px++) {
                block(world, px, y, z, state);
            }
        } else {
            for (int pz = z; pz < z+length; pz++) {
                block(world, x, y, pz, state);
            }
        }
    }

    public static void wall(ServerWorld world,int x,int z, boolean dir, int length, int height, int offset, BlockState state) {
        if (dir) {
            for (int px = x; px < x+length; px++) {
                for (int y = offset; y < offset+height; y++) {
                    block(world, px, y, z, state);
                }
            }
        } else {
            for (int pz = z; pz < z+length; pz++) {
                for (int y = offset; y < offset+height; y++) {
                    block(world, x, y, pz, state);
                }
            }
        }
    }

    public static void plane(ServerWorld world,int x,int z, int width, int depth, int offset, BlockState state) {
        for (int px = 0; px < width; px++) {
            for (int pz = 0; pz < depth; pz++) {
                block(world,px+x, offset, pz+z, state);
            }
        }
    }

    public static void chunk(ServerWorld world,int x,int z, int offset, BlockState state) {
        plane(world,x*16,z*16,16,16, offset,state);
    }

    public static void structure(ServerWorld world, int x, int y, int z, StructureTemplate template, StructurePlacementData placementData) {
        if (template == null) {
            ETBMC.LOGGER.error("Could not generate structure, because it is null. please fix");
            return;
        }
        if (template.getSize() == Vec3i.ZERO) {
            ETBMC.LOGGER.error("Size is ZERO and thus, structure does not exist. {}", template);
            return;
        }

        BlockPos pos = new BlockPos(x,y,z);
        template.place(
                world,
                pos,
                pos,
                placementData,
                Random.create(),
                Block.NOTIFY_LISTENERS
        );
    }

    public static void delete(ServerWorld world, int x, int y, int z, int width, int height, int depth) {
        for (int xx = 0; xx < width; xx++) {
            for (int yy = 0; yy < height; yy++) {
                for (int zz = 0; zz < depth; zz++) {
                    block(
                            world,
                            x + xx,
                            y + yy,
                            z + zz,
                            Blocks.AIR.getDefaultState()
                    );
                }
            }
        }
    }
}
