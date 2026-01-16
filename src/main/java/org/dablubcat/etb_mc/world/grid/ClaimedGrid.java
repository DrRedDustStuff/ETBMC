package org.dablubcat.etb_mc.world.grid;

import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;

public class ClaimedGrid extends GridGeneratable {
    /*
    This class has no value except claiming an area and keeping other Generatables from generating there
    */

    public ClaimedGrid(GridPosition position) {
        this.position = position;
    }

    @Override
    public void generate(World world) {
        ETBMC.LOGGER.info("Generated Claimed at {}", this.position);
    }
}
