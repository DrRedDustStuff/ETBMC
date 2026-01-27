package org.dablubcat.etb_mc.world.grid;

import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;

public final class ClaimedGrid extends GridGeneratable {
    /*
    This class has no value except claiming an area and keeping other Generatables from generating there
    */


    public final String claimer_position;

    public ClaimedGrid(GridPosition claimer) {
        this.claimer_position = claimer.toString();
        this.size = new GridSize(0,0);
    }

    public static GridGenerator.GeneratableEntry create(GridPosition position) {
        return new GridGenerator.GeneratableEntry(new ClaimedGrid(position), position);
    }

    @Override
    public void generate(World world, GridPosition origin) {
        ETBMC.LOGGER.info("Generated Claimed at {}", origin);
    }

    public final boolean CLAIM = true;
}
