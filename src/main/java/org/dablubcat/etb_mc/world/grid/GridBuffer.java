package org.dablubcat.etb_mc.world.grid;

import net.minecraft.entity.passive.PandaEntity;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.world.grid.structures.GridPath;
import org.dablubcat.etb_mc.world.grid.structures.GridStructure;
import org.jetbrains.annotations.NotNull;

import java.sql.Array;
import java.util.*;

public class GridBuffer {
    public static class GeneratableGridDictionary<T> {
        private final ArrayList<String> positionList;
        private final ArrayList<T> generatables;

        public int size() {
            return this.positionList.size();
        }

        public boolean isEmpty() {
            return this.positionList.isEmpty();
        }

        public T get(GridPosition key) {
            int index = positionList.indexOf(key.toString());
            if (index == -1) { return null; }
            return this.generatables.get(index);
        }

        public boolean contains(GridPosition key) {
            return this.positionList.contains(key.toString());
        }

        public T put(GridPosition key, T value) {
            this.positionList.add(key.toString());
            this.generatables.add(value);
            return value;
        }

        public T put(String key, T value) {
            this.positionList.add(key);
            this.generatables.add(value);
            return value;
        }

        public T remove(GridPosition key) {
            int index = this.positionList.indexOf(key.toString());
            if (index == -1) { return null; }
            T t = this.generatables.remove(index);
            this.positionList.remove(key.toString());
            return t;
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
    private final GeneratableGridDictionary<GridGeneratable> generated;
    private final GeneratableGridDictionary<ClaimedGrid> claims;
    private final GridPlane plane = new GridPlane(0,0,0,0);

    public int getGeneratablesInQueue() {
        return this.generatables.size();
    }

    @Override
    public String toString() {
        return this.generated.toString() + "\n" + this.claims.toString();
    }

    public void loadString(String[] generatedAndClaims) {
        String[] generated = generatedAndClaims[0].substring(1, generatedAndClaims[0].length() - 1).split(", ");
        String[] claims = generatedAndClaims[1].substring(1, generatedAndClaims[1].length() - 1).split(", ");

        for (String generatedPosition : generated) {
            this.generated.put(generatedPosition, new ClaimedGrid(GridPosition.fromString(generatedPosition), null));
        }
        for (String claimedPosition : claims) {
            if (Objects.equals(claimedPosition, "")) {
                this.claims.put(claimedPosition, new ClaimedGrid(GridPosition.fromString(claimedPosition), null));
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

    /*
     remove the claimer of the claim at the provided position
    */
    public void removeClaimer(GridPosition position) {
        GridGeneratable generatable = getClaimer(position);
        for (Object claim_raw : collectClaims(generatable)) {
            if (claim_raw == null) { continue; }
            ClaimedGrid claim = (ClaimedGrid) claim_raw;
            this.claims.remove(claim.position);
        }
        try {
            this.generatables.remove(generatable);
        } catch (Exception e) {
            ETBMC.LOGGER.warn("could not remove at {}", generatable.position);
        }
    }

    public Object[] collectClaims(GridGeneratable generatable) {
        return generatable.personalClaims.toArray();
    }

    public GridBuffer() {
        this.generatables = new Stack<>();
        this.generated = new GeneratableGridDictionary<>();
        this.claims = new GeneratableGridDictionary<>();
    }

    public GridGeneratable addGenerated(GridGeneratable generated) {
        this.generated.put(generated.getPosition(), generated);
        return generated;
    }

    public void claimAt(GridPosition position, GridGeneratable claimer) {
        ClaimedGrid claim = new ClaimedGrid(position, claimer);
        this.claims.put(position, claim);
        claimer.personalClaims.add(claim);
        ETBMC.LOGGER.info("Claimed at {} -", position);
    }

    public boolean isClaimed(GridPosition position) {
        return this.claims.get(position) != null;
    }

    public GridGeneratable getClaimer(GridPosition position) {
        return this.claims.get(position).claimer;
    }

    public boolean claimArea(GridPosition origin, GridSize size, GridGeneratable claimer) {
        int iy;
        int ix;
        for (iy = 0; iy < size.getHeight(); iy++) {
            for (ix = 0; ix < size.getWidth(); ix++) {
                if (isClaimed(origin.add(ix, iy))) {
                    /*if (getClaimer(origin.add(ix, iy)).size.getArea() > claimer.size.getArea()) {
                        this.removeClaimer(origin.add(ix, iy));
                        continue;
                    }*/
                    ETBMC.LOGGER.info("Trying to claim {} but its already claimed", origin.add(ix, iy));
                    return false;
                }
            }
        }
        for (iy = 0; iy < size.getHeight(); iy++) {
            for (ix = 0; ix < size.getWidth(); ix++) {
                claimAt(origin.add(ix, iy), claimer);
            }
        }
        return true;
    }

    public GridGeneratable push(GridGeneratable generatable) {
        if (generatable == null) { return null; }
        if (!generatable.claim(this, generatable.position)) { return null; };
        if (this.generated.positionList.contains(generatable.position.toString())) { return null; }

        this.generatables.push(generatable);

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
