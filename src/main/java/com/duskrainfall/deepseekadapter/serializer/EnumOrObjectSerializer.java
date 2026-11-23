package com.duskrainfall.deepseekadapter.serializer;

import com.duskrainfall.deepseekadapter.union.EnumOrObject;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class EnumOrObjectSerializer extends ValueSerializer<EnumOrObject> {
    @Override
    public void serialize(EnumOrObject value, JsonGenerator generator, SerializationContext context) {
        Object raw = value.getValue();

        // Enum委托给context处理
        if(raw == null) generator.writeNull();
        else context.writeValue(generator, raw);
    }
}
