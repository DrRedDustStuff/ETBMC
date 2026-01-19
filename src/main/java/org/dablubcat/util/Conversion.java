package org.dablubcat.util;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.dablubcat.etb_mc.world.grid.GridPosition;

public class Conversion {
    public static GridPosition gridPositionFromChunkPosition(ChunkPos pos) {
        return new GridPosition(pos.x * 2, pos.z * 2);
    }

    public static GridPosition gridPositionFromBlockPosition() {
        return null;
    }

    public static BlockPos blockPositionFromGridPosition(GridPosition position, int y) {
        return new BlockPos(
                position.getX() * 8,
                position.getY() * 8,
                y
        );
    }

    public static String chunkPosString(ChunkPos chunkPos) {
        return "["+chunkPos.x+":"+chunkPos.z+"]";
    }

    public static BlockPos literalChunkPosToBlockPos(ChunkPos chunkPos, int y) {
        return new BlockPos(
                chunkPos.x,
                y,
                chunkPos.z
        );
    }

    public static BlockPos literalGridPosToBlockPos(GridPosition position, int y) {
        return new BlockPos(
                position.getX(),
                y,
                position.getY()
        );
    }
}
