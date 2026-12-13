package org.dablubcat.etb_mc.world.generator;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.ArrayListDeque;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

import java.util.Queue;

public class GeneratorState extends PersistentState {
    public final Queue<ChunkPos> queue = new ArrayListDeque<>();

    public void add(ChunkPos pos) {
        queue.add(pos);
        markDirty();
    }

    public ChunkPos poll() {
        ChunkPos pos = queue.poll();

        if (pos != null) {
            markDirty();
        }

        return  pos;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList list = new NbtList();

        for (ChunkPos pos : queue) {
            NbtCompound chunk = new NbtCompound();

            chunk.putInt("X", pos.x);
            chunk.putInt("Z", pos.z);

            list.add(chunk);
        }

        nbt.put("Queue", list);

        return  nbt;
    }

    public static GeneratorState readNbt(
            NbtCompound nbt,
            RegistryWrapper.WrapperLookup registries
    ) {
        GeneratorState state = new GeneratorState();

        NbtList list = nbt.getList("Queue", NbtElement.COMPOUND_TYPE);

        for (NbtElement element : list) {
            NbtCompound chunk = (NbtCompound) element;

            state.queue.add(
                    new ChunkPos(
                            chunk.getInt("X"),
                            chunk.getInt("Z")
                    )
            );
        }

        return state;
    }
}
