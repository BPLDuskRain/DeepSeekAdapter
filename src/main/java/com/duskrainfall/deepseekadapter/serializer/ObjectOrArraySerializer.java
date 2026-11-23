package com.duskrainfall.deepseekadapter.serializer;

import com.duskrainfall.deepseekadapter.union.ObjectOrArray;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class ObjectOrArraySerializer extends ValueSerializer<ObjectOrArray> {
    @Override
    public void serialize(ObjectOrArray value, JsonGenerator generator, SerializationContext context) {
        Object raw = value.getValue();

        // 数组委托给context处理
        if(raw == null) generator.writeNull();
        else context.writeValue(generator, raw);
    }
}
