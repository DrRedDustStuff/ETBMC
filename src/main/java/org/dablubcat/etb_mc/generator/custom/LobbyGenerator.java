package org.dablubcat.etb_mc.generator.custom;

import com.ibm.icu.impl.CollectionSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.ArrayListDeque;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.atlas.Constant;
import org.dablubcat.etb_mc.world.generator.Generate;
import org.dablubcat.etb_mc.world.generator.Generator;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorBlockPool;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorStructure;
import org.dablubcat.etb_mc.world.generator.properties.GeneratorStructures;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class LobbyGenerator extends Generator {
    private final ArrayListDeque<GeneratorStructure> structureQueue = new ArrayListDeque<>();
    private final ArrayList<ChunkPos> markedChunks = new ArrayList<>();

    public static final int CORRUPTION_LEVEL_1 = 26; // corruptness >= # : 1
    public static final int CORRUPTION_LEVEL_2 = 30; // corruptness >= # : 2

    public static final float STRUCTURE_CHANCE = 0.01f;

    public final GeneratorBlockPool BLOCK_POOL = new GeneratorBlockPool();
    public final GeneratorStructures STRUCTURES = new GeneratorStructures();

    public LobbyGenerator(int version, RegistryKey<World> world, GeneratorBlockPool blockPool, GeneratorStructures structures) {
        super(version, world);

        this.BLOCK_POOL.copyFrom(blockPool);
        this.BLOCK_POOL.raiseIfOmitsAny(
                "floor_block",
                "wall_block",
                "ceiling_block",
                "ceiling_light_block"
        );

        this.STRUCTURES.copyFrom(structures);

    }

    public void firstRun(ServerWorld world) {
        STRUCTURES.init(world.getServer());
        BLOCK_POOL.init();
    }

    public void generateChunk(ServerWorld world, WorldChunk chunk, ChunkPos chunkPos) {
        BlockPos pos = chunkPos.getStartPos();

        boolean generate_structure = !STRUCTURES.isEmpty() && (random.nextFloat() < STRUCTURE_CHANCE);

        if (generate_structure) {
            GeneratorStructure structure = STRUCTURES.getRandom();
            structureQueue.add(structure.setPos(pos.getX(), pos.getZ()));
            int x = structure.sizeX / 16;
            int z = structure.sizeZ / 16;
            for (int xx = 0; xx < x; xx++) {
                for (int zz = 0; zz < z; zz++) {
                    markedChunks.add(new ChunkPos(chunkPos.x + xx, chunkPos.z + zz));
                }
            }
        } else if (!markedChunks.contains(chunkPos)) {
            generateNormal(world, pos);
        }

        if (!structureQueue.isEmpty()) {
            GeneratorStructure structure = structureQueue.poll();
            assert structure != null;
            Generate.delete(world, structure.posX, 16, structure.posZ, 32, 16, 32);
            Generate.structure(world, structure.posX, 16 + structure.offsetY, structure.posZ, structure.getTemplate(), structure.getPlacementData());
            if (structure.generateFloor) {
                Generate.plane(
                        world,
                        structure.posX, structure.posZ,
                        structure.sizeX, structure.sizeZ,
                        16,
                        this.BLOCK_POOL.get("floor_block")
                );
            }
            if (structure.generateCeiling) {
                Generate.plane(
                        world,
                        structure.posX, structure.posZ,
                        structure.sizeX, structure.sizeZ,
                        21,
                        this.BLOCK_POOL.get("ceiling_block")
                );
            }
        }
    }

    public void generateNormal(ServerWorld world, BlockPos pos) {

        Generate.plane(
                world,
                pos.getX(), pos.getZ(),
                16, 16,
                16,
                this.BLOCK_POOL.get("floor_block")
        );
        Generate.plane(
                world,
                pos.getX(), pos.getZ(),
                16, 16,
                21,
                this.BLOCK_POOL.get("ceiling_block")
        );

        // -1 ... 1 * 16 : -16 ... 16 + 16: 0 ... 32
        // Creating a 0 to 32 range
        int corruptness = Math.toIntExact(Math.round(noise.sample(pos.getX(), pos.getZ()) * 16 + 16));
        int corruptionLevel;
        if (corruptness > CORRUPTION_LEVEL_2) {
            corruptionLevel = 2;
        } else if (corruptness > CORRUPTION_LEVEL_1) {
            corruptionLevel = 1;
        } else {
            corruptionLevel = 0;
        }
        corruptness = corruptness / 4;

        int scale = 4;
        int count = 4;
        for (int x = 0; x < count; x++) {
            for (int y = 0; y < count; y++) {
                Generate.block(
                        world,
                        pos.getX() + x*scale,
                        21,
                        pos.getZ() + y*scale,
                        this.BLOCK_POOL.get("ceiling_light_block")
                );
            }
        }

        int numWalls = getWallsNum(corruptionLevel,corruptness);
        for (int i = 0; i < numWalls; i++) {
            // Calculate values
            int height = getHeight(corruptionLevel,corruptness);
            int offset = getOffset(corruptionLevel,corruptness);
            int length = getWallLength(corruptionLevel,corruptness);

            Generate.wall(
                    world,
                    pos.getX() + random.nextInt(15), // X start
                    pos.getZ() + random.nextInt(15),    // Z Start
                    random.nextBoolean(),                      // Direction [True=X False=Z]
                    length,                                    // Length (Uniformed)
                    height,                                    // Height (Uniformed)
                    17+offset,                                 // Offset (Uniformed)
                    this.BLOCK_POOL.get("wall_block")
            );
        }
    }

    public int getHeight(int corruptionLevel,int corruptness) {
        return random.nextInt(4) == 1 ? 2 : 4;
    }

    public int getOffset(int corruptionLevel,int corruptness) {
        return random.nextInt(transformByCorruption(corruptionLevel,0,2,4)+1);
    }

    public int getWallsNum(int corruptionLevel,int corruptness) {
        return random.nextInt(corruptionLevel == 0 ? 8 : corruptionLevel == 1 ? 6 : 4);
    }

    public int getWallLength(int corruptionLevel,int corruptness) {
        return random.nextBetween(1+corruptness / 4, 15-(corruptness / 2));
    }

    public int transformByCorruption(int corruptionLevel, int a, int b, int c) {
        return corruptionLevel == 0 ? a : corruptionLevel == 1 ? b : c;
    }
}
