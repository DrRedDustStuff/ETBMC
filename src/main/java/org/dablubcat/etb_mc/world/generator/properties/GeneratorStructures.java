package org.dablubcat.etb_mc.world.generator.properties;

import net.minecraft.server.MinecraftServer;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.random.Random;
import org.dablubcat.etb_mc.ETBMC;

import java.util.ArrayList;
import java.util.Optional;

public class GeneratorStructures extends GeneratorProperties<String, GeneratorStructure> {
    public static GeneratorStructures create() {return new GeneratorStructures();}

    public StructureTemplateManager structureTemplateManage;

    @Override
    public GeneratorStructures add(String name, GeneratorStructure structure) {this.map.put(name, structure); return this;}

    @Override
    public GeneratorStructure get(String name) {return this.map.get(name);}

    @Override
    public GeneratorProperties<String, GeneratorStructure> copyFrom(GeneratorProperties<String, GeneratorStructure> generatorProperties) {
        this.map.putAll(generatorProperties.map);
        return this;
    }

    public GeneratorStructure getRandom() {
        double totalWeight = 0;
        ArrayList<Double> weights = new ArrayList<>();
        ArrayList<GeneratorStructure> items = new ArrayList<>();

        for (GeneratorStructure structure : this.map.values()) {
            totalWeight += structure.weight;
            weights.add((double) structure.weight);
            items.add(structure);
        }

        double randomValue = Math.random() * totalWeight;

        for (int i = 0; i < this.map.size(); i++) {
            randomValue -= weights.get(i);
            if (randomValue <= 0) {
                return items.get(i);
            }
        }

        return items.getLast();
    }

    public void init(MinecraftServer server) {
        this.structureTemplateManage = server.getStructureTemplateManager();
        for (GeneratorStructure structure : this.map.values()) {
            Optional<StructureTemplate> structureTemplate = this.structureTemplateManage.getTemplate(structure.structure_id);

            if (structureTemplate.isEmpty()) {
                ETBMC.LOGGER.warn("Structure {} does not exist, and cannot be used", structure.structure_id);
                continue;
            };

            structure.template = structureTemplate.get();
        }
    }
}
