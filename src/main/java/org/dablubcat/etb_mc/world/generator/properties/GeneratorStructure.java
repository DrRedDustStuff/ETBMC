package org.dablubcat.etb_mc.world.generator.properties;

import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.test.TestStructurePlacer;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public final class GeneratorStructure {
    public Identifier structure_id;
    protected StructureTemplate template;
    StructurePlacementData placementData = new StructurePlacementData()
            .setRotation(BlockRotation.NONE)
            .setMirror(BlockMirror.NONE)
            .setRandom(Random.create())
            .setUpdateNeighbors(true);
    public float weight;
    public int sizeX;
    public int sizeZ;
    public int offsetY;

    public int posX;
    public int posZ;

    public boolean generateCeiling = true;
    public boolean generateFloor = true;

    public StructureTemplate getTemplate() {
        return this.template;
    }
    public StructurePlacementData getPlacementData() {
        return this.placementData;
    }

    private GeneratorStructure(Identifier id) {
        this.structure_id = id;
    }

    public static GeneratorStructure create(Identifier id, int sizeX, int sizeZ, int offsetY, float weight, boolean ceiling, boolean floor) {
        var structure = new GeneratorStructure(id);

        structure.sizeX = sizeX;
        structure.sizeZ = sizeZ;
        structure.offsetY = offsetY;
        structure.weight = weight;

        structure.generateCeiling = ceiling;
        structure.generateFloor = floor;

        return structure;
    }

    public static GeneratorStructure createSimple(Identifier id, int sizeX, int sizeZ, float weight) {
        return create(id, 16*sizeX, 16*sizeZ, 0, weight, true, true);
    }

    public static GeneratorStructure createWith(Identifier id, int sizeX, int sizeZ, int offsetY, float weight) {
        return create(id, sizeX, sizeZ, offsetY, weight, true, true);
    }

    public static GeneratorStructure createWithout(Identifier id, int sizeX, int sizeZ, int offsetY, float weight) {
        return  create(id, sizeX, sizeZ, offsetY, weight, false, false);
    }

    public GeneratorStructure setPos(int x, int z) {
        this.posX = x;
        this.posZ = z;
        return this;
    }

    @Override
    public String toString() {
        return "[Structure: " + this.structure_id.getNamespace() + ":" + this.structure_id.getPath() + "]";
    }
}
