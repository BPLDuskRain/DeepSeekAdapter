package com.duskrainfall.deepseekadapter.httpclient;

import com.duskrainfall.deepseekadapter.serializer.EnumOrObjectSerializer;
import com.duskrainfall.deepseekadapter.serializer.ObjectOrArraySerializer;
import com.duskrainfall.deepseekadapter.serializer.StringOrArraySerializer;
import com.duskrainfall.deepseekadapter.union.EnumOrObject;
import com.duskrainfall.deepseekadapter.union.ObjectOrArray;
import com.duskrainfall.deepseekadapter.union.StringOrArray;
import com.duskrainfall.deepseekadapter.utils.ArgumentTransformer;
import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/**
 * 自定义jackson映射器
 */
final class InternalJackson {

    private InternalJackson() {}

    private static final JsonMapper MAPPER = JsonMapper.builder()
            // 小驼峰转下划线
            .propertyNamingStrategy(ArgumentTransformer.NAME_STRATEGY)
            // 不序列化null
            .changeDefaultPropertyInclusion(include -> include.withValueInclusion(JsonInclude.Include.NON_NULL))
            .addModule(new SimpleModule("UnionType")
                    .addSerializer(EnumOrObject.class, new EnumOrObjectSerializer())
                    .addSerializer(ObjectOrArray.class, new ObjectOrArraySerializer())
                    .addSerializer(StringOrArray.class, new StringOrArraySerializer())
            ).build();

    public static JsonMapper getMapper() {
        return MAPPER;
    }
}
