package org.dablubcat.etb_mc.world.grid;

public final class GridSurround {
    public GridGeneratable nw;
    public GridGeneratable n;
    public GridGeneratable ne;
    public GridGeneratable e;
    public GridGeneratable se;
    public GridGeneratable s;
    public GridGeneratable sw;
    public GridGeneratable w;

    public GridSurround(
            GridGeneratable nw,
            GridGeneratable n,
            GridGeneratable ne,
            GridGeneratable e,
            GridGeneratable se,
            GridGeneratable s,
            GridGeneratable sw,
            GridGeneratable w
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
