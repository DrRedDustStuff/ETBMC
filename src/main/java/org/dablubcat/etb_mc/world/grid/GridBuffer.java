package org.dablubcat.etb_mc.world.grid;

import net.minecraft.entity.passive.PandaEntity;
import org.dablubcat.etb_mc.ETBMC;
import org.jetbrains.annotations.NotNull;

import java.sql.Array;
import java.util.*;

public class GridBuffer {
    public class GeneratableGridDictionary {
        private ArrayList<String> positionList;
        private ArrayList<GridGeneratable> generatables;

        public int size() {
            return this.positionList.size();
        }

        public boolean isEmpty() {
            return this.positionList.isEmpty();
        }

        public GridGeneratable get(GridPosition key) {
            return this.generatables.get(positionList.indexOf(key.toString()));
        }

        public GridGeneratable put(GridPosition key, GridGeneratable value) {
            this.positionList.add(key.toString());
            this.generatables.add(value);
            return value;
        }

        public GridGeneratable put(String key, GridGeneratable value) {
            this.positionList.add(key);
            this.generatables.add(value);
            return value;
        }

        public GridGeneratable remove(GridPosition key) {
            return this.generatables.remove(this.positionList.indexOf(key.toString()));
        }

        public void clear() {
            this.generatables.clear();
            this.positionList.clear();
        }

        public GeneratableGridDictionary() {
            this.positionList = new ArrayList<>();
            this.generatables = new ArrayList<>();
        }

        @Override
        public String toString() {
            return this.positionList.toString();
        }
    }

    private final Stack<GridGeneratable> generatables;
    private final GeneratableGridDictionary generated;
    private final GeneratableGridDictionary claims;
    private final GridPlane plane = new GridPlane(0,0,0,0);

    @Override
    public String toString() {
        return this.generated.toString() + "\n" + this.claims.toString();
    }

    public void loadString(String[] generatedAndClaims) {
        String[] generated = generatedAndClaims[0].substring(1, generatedAndClaims[0].length() - 1).split(", ");
        String[] claims = generatedAndClaims[1].substring(1, generatedAndClaims[1].length() - 1).split(", ");

        for (String generatedPosition : generated) {
            this.generated.put(generatedPosition, new ClaimedGrid(GridPosition.fromString(generatedPosition)));
        }
        for (String claimedPosition : claims) {
            if (Objects.equals(claimedPosition, "")) {
                this.claims.put(claimedPosition, new ClaimedGrid(GridPosition.fromString(claimedPosition)));
            }
        }
    }

    public GridSurround getAround(@NotNull GridPosition position) {
        return new GridSurround(
                this.getAt(position.add(-1, 1)), // nw
                this.getAt(position.add(0, 1)),  // n
                this.getAt(position.add(1, 1)),  // ne
                this.getAt(position.add(1, 0)),  // e
                this.getAt(position.add(1, -1)), // se
                this.getAt(position.add(0, -1)), // s
                this.getAt(position.add(-1, 1)), // sw
                this.getAt(position.add(-1, 0))  // w
        );
    }

    public GridGeneratable getAt(GridPosition position) {
        return this.generated.get(position);
    }

    public GridBuffer() {
        this.generatables = new Stack<>();
        this.generated = new GeneratableGridDictionary();
        this.claims = new GeneratableGridDictionary();
    }

    public GridGeneratable addGenerated(GridGeneratable generated) {
        this.generated.put(generated.getPosition(), generated);
        return generated;
    }

    public void claimAt(GridPosition position) {
        this.claims.put(position, new ClaimedGrid(position));
        ETBMC.LOGGER.info("Claimed at {} -", position);
    }

    public void claimArea(GridPosition origin, GridSize size) {
        for (int iy = 0; iy < size.getHeight(); iy++) {
            for (int ix = 0; ix < size.getWidth(); ix++) {
                claimAt(origin.add(ix, iy));
            }
        }
    }

    public GridGeneratable push(GridGeneratable generatable) {
        if (generatable == null) { return null; }
        if (this.claims.positionList.contains(generatable.position.toString())) { return null; }
        if (this.generated.positionList.contains(generatable.position.toString())) { return null; }
        this.generatables.push(generatable);

        this.claimArea(generatable.getPosition(), generatable.size);

        this.plane.upscale(generatable.getPosition());
        ETBMC.LOGGER.info("Pushed generatable in chunk {} at {}", generatable.chunk.getPos().toString(), generatable.position.toString());
        return generatable;
    }

    public GridGeneratable pop() {
        GridGeneratable popped = this.generatables.pop();
        ETBMC.LOGGER.info("Popped (using) generatable in chunk {} at {}", popped.chunk.getPos().toString(), popped.position.toString());
        return popped;
    }

    public GridGeneratable popAndAddGenerated() {
        GridGeneratable popped = this.pop();
        try {
            return this.addGenerated(popped);
        } catch (NullPointerException e) {
            ETBMC.LOGGER.warn("[GRID_BUFFER] the popped value has a null pointer");
            return null;
        }
    }

    public void clear() {
        this.generatables.clear();
        this.generated.clear();
    }

    public boolean isGenerated() {
        return this.generatables.isEmpty();
    }
}
