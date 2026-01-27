package org.dablubcat.etb_mc.world.grid;

public final class GridSurround {
    public GridGenerator.GeneratableEntry nw;
    public GridGenerator.GeneratableEntry n;
    public GridGenerator.GeneratableEntry ne;
    public GridGenerator.GeneratableEntry e;
    public GridGenerator.GeneratableEntry se;
    public GridGenerator.GeneratableEntry s;
    public GridGenerator.GeneratableEntry sw;
    public GridGenerator.GeneratableEntry w;

    public GridSurround(
            GridGenerator.GeneratableEntry nw,
            GridGenerator.GeneratableEntry n,
            GridGenerator.GeneratableEntry ne,
            GridGenerator.GeneratableEntry e,
            GridGenerator.GeneratableEntry se,
            GridGenerator.GeneratableEntry s,
            GridGenerator.GeneratableEntry sw,
            GridGenerator.GeneratableEntry w
            ) {
        this.nw = nw;
        this.n = n;
        this.ne = ne;
        this.e = e;
        this.se = se;
        this.s = s;
        this.sw = sw;
        this.w = w;
    }
}
