package com.duskrainfall.deepseekadapter.chatcompletions.function;

import com.duskrainfall.deepseekadapter.annotation.ToolParam;
import com.duskrainfall.deepseekadapter.utils.ArgumentTransformer;
import com.duskrainfall.deepseekadapter.utils.ReflectHelper;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.time.temporal.Temporal;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * JSON模式类
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JSONSchema {
    public enum JsonType {
        OBJECT("object"),
        ARRAY("array"),
        STRING("string"),
        NUMBER("number"),
        INTEGER("integer"),
        BOOLEAN("boolean");

        private final String value;
        JsonType(String value) {
            this.value = value;
        }
        @JsonValue
        public String getValue() {
            return value;
        }
    }

    /**
     * 参数的数据类型
     */
    @JsonProperty("type")
    private JsonType type;
    /**
     * 参数的功能描述，供模型理解该参数的含义
     */
    @Nullable
    @JsonProperty("description")
    private String description;
    /**
     * type 为 object 时，描述对象的各个属性
     */
    @Nullable
    @JsonProperty("properties")
    private Map<String, JSONSchema> properties;
    /**
     * type 为 object 时，声明哪些属性是必填的
     */
    @Nullable
    @JsonProperty("required")
    private List<String> required;
    /**
     * type 为 array 时，描述数组元素的 schema
     */
    @Nullable
    @JsonProperty("items")
    private JSONSchema items;

    /**
     * type 为 enum 时声明候选值
     */
    @Nullable
    @JsonProperty("enum")
    private List<Object> enumValues;

    public JSONSchema() {}

    public JSONSchema(JsonType type, @Nullable String description){
        this.type = type;
        this.description = description;
    }

    public static JSONSchema schemaOf(Type type, String description) {
        return schemaOf(type, description, new LinkedHashSet<>());
    }

    private static JSONSchema schemaOf(Type type, String description, Set<Class<?>> path) {
        Class<?> rawClass = ReflectHelper.rawClassOf(type);
        JsonType classJsonType = typeOf(rawClass);

        JSONSchema schema = new JSONSchema(classJsonType, description);

        if (rawClass.isEnum()) {
            fillEnumSchema(schema, rawClass);
            return schema;
        }

        switch (classJsonType) {
            case OBJECT -> fillObjectSchema(schema, rawClass, path);
            case ARRAY -> fillArraySchema(schema, type, rawClass, path);
            default -> {}
        }

        return schema;
    }

    private static JsonType typeOf(Class<?> rawClass) {
        // Array：数组、集合、可迭代对象
        if (rawClass.isArray() || Collection.class.isAssignableFrom(rawClass) || Iterable.class.isAssignableFrom(rawClass)) {
            return JsonType.ARRAY;
        }
        // String：字符串、字符、枚举、日期、时间、标识
        if (rawClass == String.class || rawClass == char.class || rawClass == Character.class
                || CharSequence.class.isAssignableFrom(rawClass) || rawClass.isEnum()
                || Date.class.isAssignableFrom(rawClass) || Temporal.class.isAssignableFrom(rawClass)
                || rawClass == UUID.class || rawClass == URI.class || rawClass == URL.class) {
            return JsonType.STRING;
        }
        // Number：浮点型
        if (rawClass == float.class || rawClass == Float.class
                || rawClass == double.class || rawClass == Double.class
                || rawClass == BigDecimal.class || rawClass == Number.class) {
            return JsonType.NUMBER;
        }
        // Integer：整型
        if (rawClass == byte.class || rawClass == Byte.class
                || rawClass == short.class || rawClass == Short.class
                || rawClass == int.class || rawClass == Integer.class || rawClass == AtomicInteger.class
                || rawClass == long.class || rawClass == Long.class || rawClass == AtomicLong.class
                || rawClass == BigInteger.class) {
            return JsonType.INTEGER;
        }
        // Boolean：布尔型
        if (rawClass == boolean.class || rawClass == Boolean.class || rawClass == AtomicBoolean.class) {
            return JsonType.BOOLEAN;
        }
        return JsonType.OBJECT;
    }

    private static void fillObjectSchema(JSONSchema schema, Class<?> rawClass, Set<Class<?>> path) {
        // 对象不解析
        if (rawClass == Object.class) return;
        // map不解析
        if (Map.class.isAssignableFrom(rawClass)) return;

        if (path == null) path = new LinkedHashSet<>();
        // 递归过深/成环防护
        if (ReflectHelper.MAX_DEPTH <= path.size() || path.contains(rawClass)) return;
        path.add(rawClass);

        try {
            Map<String, Field> fields = ReflectHelper.collectAllFields(rawClass);
            Map<String, JSONSchema> properties = new LinkedHashMap<>();
            List<String> required = new ArrayList<>();

            for (String name : fields.keySet()) {
                Field field = fields.get(name);

                ToolParam meta = field.getAnnotation(ToolParam.class);
                if (meta == null) continue;

                // 保证对象内字段名符合JSON规范
                String jsonName = ArgumentTransformer.toJsonName(name);
                if (properties.containsKey(jsonName)) {
                    throw new IllegalArgumentException(
                            "字段名转换后冲突：" + rawClass.getName() + " -> " + jsonName
                    );
                }
                properties.put(jsonName, schemaOf(
                        field.getGenericType(), // 传泛型信息
                        meta.description(),
                        path
                ));
                if (meta.required()) required.add(jsonName);
            }

            schema.setProperties(properties.isEmpty() ? null : properties);
            schema.setRequired(required.isEmpty() ? null : required);
        } finally {
            path.remove(rawClass);
        }
    }

    private static void fillArraySchema(JSONSchema schema, Type type, @Nullable Class<?> rawClass, Set<Class<?>> path) {
        JSONSchema itemSchema = schemaOf(ReflectHelper.itemTypeOf(type, rawClass), null, path);
        schema.setItems(itemSchema);
    }

    private static void fillEnumSchema(JSONSchema schema, Class<?> rawClass) {
        // @JsonFormat(shape = OBJECT) 会被 Jackson 序列化成对象
        JsonFormat format = rawClass.getAnnotation(JsonFormat.class);
        if (format != null && format.shape() == JsonFormat.Shape.OBJECT) {
            throw new IllegalArgumentException(
                    "不支持序列化为对象的枚举：" + rawClass.getName()
            );
        }

        // 找@JsonValue注解的方法，用于将枚举值转换为JSON
        Method toJsonMethod = null;
        for (Method method : rawClass.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(JsonValue.class)) continue;

            // @JsonValue 方法应当是无参方法，来自Jackson要求
            if (method.getParameterCount() != 0) {
                throw new IllegalArgumentException(
                        "@JsonValue 方法应当无参：" + rawClass.getName() + "#" + method.getName()
                );
            }

            if (toJsonMethod == null) toJsonMethod = method;
            else throw new IllegalArgumentException(
                    "枚举类只能有一个@JsonValue注解的方法：" + rawClass.getName()
            );
        }
        // 如果没有@JsonValue注解的方法，则默认使用枚举值的字符串表示
        JsonType enumJsonType = toJsonMethod == null ? JsonType.STRING : typeOf(toJsonMethod.getReturnType());
        switch (enumJsonType) {
            case STRING, INTEGER, NUMBER, BOOLEAN -> {
                schema.setType(enumJsonType);

                List<Object> objects = ReflectHelper.enumValuesOf(rawClass, toJsonMethod);
                if (objects == null) throw new IllegalArgumentException("枚举类不能为空：" + rawClass.getName());

                schema.setEnumValues(objects);
            }
            default -> throw new IllegalArgumentException(
                    "枚举 @JsonValue 返回类型无法映射为标量："
                            + rawClass.getName() + " -> " + enumJsonType
            );
        }
     }

    public JsonType getType() {
        return type;
    }
    public void setType(JsonType type) {
        this.type = type;
    }

    @Nullable
    public String getDescription() {
        return description;
    }
    public void setDescription(@Nullable String description) {
        this.description = description;
    }

    @Nullable
    public Map<String, JSONSchema> getProperties() {
        return properties;
    }
    public void setProperties(@Nullable Map<String, JSONSchema> properties) {
        this.properties = properties;
    }

    @Nullable
    public List<String> getRequired() {
        return required;
    }
    public void setRequired(@Nullable List<String> required) {
        this.required = required;
    }

    @Nullable
    public JSONSchema getItems() {
        return items;
    }
    public void setItems(@Nullable JSONSchema items) {
        this.items = items;
    }

    @Nullable
    public List<Object> getEnumValues() {
        return enumValues;
    }
    public void setEnumValues(@Nullable List<Object> enumValues) {
        this.enumValues = enumValues;
    }
}
