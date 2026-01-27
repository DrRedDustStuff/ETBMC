package org.dablubcat.etb_mc.world.grid;

import net.minecraft.entity.passive.PandaEntity;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.grid.structures.GridPath;
import org.dablubcat.etb_mc.world.grid.structures.GridStructure;
import org.dablubcat.util.Conversion;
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

    private final Stack<GridGenerator.GeneratableEntry> generatables;
    private final GeneratableGridDictionary<GridGenerator.GeneratableEntry> generated;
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
            this.generated.put(generatedPosition, ClaimedGrid.create(GridPosition.fromString(generatedPosition)));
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

    public GridGenerator.GeneratableEntry getAt(GridPosition position) {
        return this.generated.get(position);
    }

    public Object[] collectClaims(GridGeneratable generatable) {
        return generatable.personalClaims.toArray();
    }

    public GridBuffer() {
        this.generatables = new Stack<>();
        this.generated = new GeneratableGridDictionary<>();
        this.claims = new GeneratableGridDictionary<>();
    }

    public GridGenerator.GeneratableEntry addGenerated(GridGenerator.GeneratableEntry generated) {
        this.generated.put(generated.position, generated);
        return generated;
    }

    public GridGenerator.GeneratableEntry addGenerated(GridGenerator.GeneratableEntry entry, GridPosition position) {
        this.generated.put(position, entry);
        return entry;
    }

    public void claimAt(GridPosition position) {
        ClaimedGrid claim = new ClaimedGrid(position);
        this.claims.put(position, claim);
        ETBMC.LOGGER.info("Claimed at {}", position);
    }

    public boolean isClaimed(GridPosition position) {
        return this.claims.get(position) != null;
    }

    public String getClaimer(GridPosition position) {
        return this.claims.get(position).claimer_position;
    }

    public GridPosition getShift(GridPosition origin, GridSize size) {
        GridPosition delta = new GridPosition(0,0);

        for (int iy = 0; iy < size.getHeight(); iy++) {
            for (int ix = 0; ix < size.getWidth(); ix++) {
                if (isClaimed(origin.add(ix, iy))) {
                    delta.updscale(ix + 1, iy + 1);
                    ETBMC.LOGGER.info("current delta is {}", delta);
                }
            }
        }

        return delta;
    }

    public boolean claimArea(GridPosition origin, GridSize size) {
        GridPosition shift = getShift(origin, size);
        if (shift.biggerThan(size)) {
            ETBMC.LOGGER.info("Shift is bigger than entry. shift: {}, origin: {}, size: {}", shift, origin, size);
            return false;
        }

        GridPosition position = origin.subtract(shift);

        for (int iy = 0; iy < size.getHeight(); iy++) {
            for (int ix = 0; ix < size.getWidth(); ix++) {
                if (isClaimed(position.add(ix, iy))) {
                    debug_block_queue.add(new GridGenerator.QueuedBlock(Conversion.literalGridPosToBlockPos(position.add(ix,iy), 2), ETBMCData.BlockStates.RED_WOOL));
                    ETBMC.LOGGER.info("tried to claim at {} but its already claimed", position);
                    return false;
                }
            }
        }

        for (int iy = 0; iy < size.getHeight(); iy++) {
            for (int ix = 0; ix < size.getWidth(); ix++) {
                claimAt(position.add(ix, iy));
            }
        }
        return true;
    }

    public Stack<GridGenerator.QueuedBlock> debug_block_queue;

    public GridGeneratable push(GridGeneratable generatable, GridPosition position, Stack<GridGenerator.QueuedBlock> debug_block_queue) {
        this.debug_block_queue = debug_block_queue;
        if (generatable == null) { return null; }

        GridPosition shift = getShift(position, generatable.size);

        if (shift.biggerThan(generatable.size)) {
            return null;
        }

        position = position.add(shift);
        ETBMC.LOGGER.info("Pushed generatable {} by {}", generatable, shift);

        if (!generatable.claim(this, position)) { return null; };
        if (this.generated.positionList.contains(position.toString())) { return null; }

        this.generatables.push(new GridGenerator.GeneratableEntry(generatable, position));

        this.plane.upscale(position);
        ETBMC.LOGGER.info("Pushed generatable {}", position);
        return generatable;
    }

    public GridGenerator.GeneratableEntry pop() {
        GridGenerator.GeneratableEntry popped = this.generatables.pop();
        ETBMC.LOGGER.info("Popped (using) generatable at {}", popped.position.toString());
        return popped;
    }

    public void clear() {
        this.generatables.clear();
        this.generated.clear();
    }

    public boolean isGenerated() {
        return this.generatables.isEmpty();
    }
}
