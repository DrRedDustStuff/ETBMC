package org.dablubcat.etb_mc.world.grid;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Stack;

public class GridBuffer {
    public class GeneratedGridDictionary {
        private List<GridPosition> positionList;
        private List<GridGeneratable> generatables;

        public int size() {
            return this.positionList.size();
        }

        public boolean isEmpty() {
            return this.positionList.isEmpty();
        }

        public GridGeneratable get(GridPosition key) {
            return this.generatables.get(positionList.indexOf(key));
        }

        public GridGeneratable put(GridPosition key, GridGeneratable value) {
            this.positionList.add(key);
            this.generatables.add(value);
            return value;
        }

        public GridGeneratable remove(GridPosition key) {
            return this.generatables.remove(this.positionList.indexOf(key));
        }

        public void clear() {
            this.generatables.clear();
            this.positionList.clear();
        }
    }

    private Stack<GridGeneratable> generatables;
    private GeneratedGridDictionary generated;
    private GridPlane plane = new GridPlane(0,0,0,0);
    private float scale = 1f;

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

    public GridBuffer(float scale) {
        this.scale = scale;
        this.generatables = new Stack<>();
    }

    public GridGeneratable addGenerated(GridGeneratable generated) {
        this.generated.put(generated.getPosition(), generated);
        return generated;
    }

    public GridGeneratable push(GridGeneratable generatable) {
        this.generatables.push(generatable);
        this.plane.upscale(generatable.getPosition());
        return generatable;
    }

    public GridGeneratable pop() {
        return this.generatables.pop();
    }

    public GridGeneratable popAndAddGenerated() {
        return this.addGenerated(this.pop());
    }

    public void clear() {
        this.generatables.clear();
        this.generated.clear();
    }
}
