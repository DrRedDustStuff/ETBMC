package org.dablubcat.etb_mc.world.grid.data_loading;

import com.google.gson.JsonElement;

public class GeneratorDataElement {
    private final JsonElement value;
    public GeneratorDataElement(JsonElement value) {
        this.value = value;
    }
    public static GeneratorDataElement get(JsonElement value) {
        return new GeneratorDataElement(value);
    }
    public String getString() {
        return this.value.getAsString();
    }
    public long getLong() {
        return this.value.getAsLong();
    }
    public int getInt() {
        return this.value.getAsInt();
    }
    public Object[] getArray() {
        return this.value.getAsJsonArray().asList().toArray();
    }
}
