package com.duskrainfall.deepseekadapter.serializer;

import com.duskrainfall.deepseekadapter.union.StringOrArray;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class StringOrArraySerializer extends ValueSerializer<StringOrArray> {
    @Override
    public void serialize(StringOrArray value, JsonGenerator generator, SerializationContext context) {
        Object raw = value.getValue();

        // String委托给context处理
        if(raw == null) generator.writeNull();
        else context.writeValue(generator, raw);
    }
}
