package org.dablubcat.etb_mc.world.grid.data_loading;

import com.google.gson.JsonObject;
import org.dablubcat.util.Dict;

public class GeneratorData {
    private Dict<String, GeneratorDataElement> data;
    public GeneratorData(JsonObject data) {
        for (String string : data.keySet()) {
            data.add(string, data.get(string));
        }
    }
    public static GeneratorData of(JsonObject data) {
        return new GeneratorData(data);
    }
    public Object get(String name, GeneratorDataType type) {
        return switch (type) {
            case INT -> getInt(name);
            case LONG -> getLong(name);
            case STRING -> getString(name);
        };
    }

    private String getString(String name) {
        return this.data.get(name).getString();
    }
    private int getInt(String name) {
        return this.data.get(name).getInt();
    }
    private long getLong(String name) {
        return this.data.get(name).getLong();
    }
}
