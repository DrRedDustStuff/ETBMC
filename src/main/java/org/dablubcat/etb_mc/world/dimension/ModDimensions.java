package org.dablubcat.etb_mc.world.dimension;

import net.minecraft.entity.ai.goal.WolfBegGoal;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.DimensionTypes;
import org.dablubcat.etb_mc.ETBMC;

import java.util.Objects;
import java.util.OptionalLong;

public class ModDimensions {

    public static final RegistryKey<DimensionOptions> BACKROOMS_KEY = RegistryKey.of(RegistryKeys.DIMENSION,
            ETBMC.getId("backrooms"));
    public static final RegistryKey<World> BACKROOMS_LEVEL_KEY = RegistryKey.of(RegistryKeys.WORLD,
            ETBMC.getId("backrooms"));
    public static final RegistryKey<DimensionType> BACKROOMS_TYPE = RegistryKey.of(RegistryKeys.DIMENSION_TYPE,
            ETBMC.getId("backrooms_type"));

    public static final RegistryKey<DimensionOptions> POOLROOMS_KEY = RegistryKey.of(RegistryKeys.DIMENSION,
            ETBMC.getId("poolrooms"));
    public static final RegistryKey<World> POOLROOMS_LEVEL_KEY = RegistryKey.of(RegistryKeys.WORLD,
            ETBMC.getId("poolrooms"));
    public static final RegistryKey<DimensionType> POOLROOMS_TYPE = RegistryKey.of(RegistryKeys.DIMENSION_TYPE,
            ETBMC.getId("poolrooms_type"));

    public static void bootstrapType(Registerable<DimensionType> context) {
        context.register(BACKROOMS_TYPE, new DimensionType(
                OptionalLong.of(0),
                false,
                false,
                false,
                false,
                16,
                true,
                false,
                0,
                256, 256,
                BlockTags.INFINIBURN_OVERWORLD,
                DimensionTypes.OVERWORLD_ID,
                1.0f,
                new DimensionType.MonsterSettings(false, false, UniformIntProvider.create(0, 0), 0)
        ));
        context.register(POOLROOMS_TYPE, new DimensionType(
                OptionalLong.of(0),
                false,
                false,
                false,
                false,
                16,
                true,
                false,
                0,
                256, 256,
                BlockTags.INFINIBURN_OVERWORLD,
                DimensionTypes.OVERWORLD_ID,
                1.0f,
                new DimensionType.MonsterSettings(false, false, UniformIntProvider.create(0, 0), 0)
        ));
    }

    public static boolean isMyDimension(World world, RegistryKey<World> dimension) {
        return world.getRegistryKey().equals(dimension);
    }

    public static boolean isBackroomsDimension(World world) {
        return (Objects.equals(world.getRegistryKey().getRegistry().getNamespace(), "etb_mc"));
    }

}
