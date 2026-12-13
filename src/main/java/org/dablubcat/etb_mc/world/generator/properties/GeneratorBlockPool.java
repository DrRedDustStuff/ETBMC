package org.dablubcat.etb_mc.world.generator.properties;

import net.minecraft.block.BlockState;

public class GeneratorBlockPool extends GeneratorProperties<String, BlockState> {
    public static GeneratorBlockPool create() {return new GeneratorBlockPool();}

    @Override
    public GeneratorBlockPool add(String name, BlockState block) {this.map.put(name,block); return this;}

    @Override
    public BlockState get(String name) {return this.map.get(name);}

    @Override
    public GeneratorProperties<String, BlockState> copyFrom(GeneratorProperties<String, BlockState> generatorProperties) {
        this.map.putAll(generatorProperties.map);
        return this;
    }


}
