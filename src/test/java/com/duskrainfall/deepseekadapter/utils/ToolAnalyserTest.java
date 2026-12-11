package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.annotation.ToolIgnore;
import com.duskrainfall.deepseekadapter.annotation.ToolMethod;
import com.duskrainfall.deepseekadapter.annotation.ToolParam;
import com.duskrainfall.deepseekadapter.function.Function;
import com.duskrainfall.deepseekadapter.function.JSONSchema;
import com.duskrainfall.deepseekadapter.tool.FunctionTool;
import com.duskrainfall.deepseekadapter.tool.Tool;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ToolAnalyserTest {

    enum Mode {
        FAST, SLOW
    }

    enum RenamedMode {
        @JsonProperty("fast") FAST,
        @JsonProperty("slow") SLOW
    }

    enum Code {
        A(1), B(2);

        private final int code;

        Code(int code) {
            this.code = code;
        }

        @JsonValue
        public int getCode() {
            return code;
        }
    }

    static class Query {
        @ToolParam(description = "用户名")
        private String userName;

        @ToolParam(description = "年龄", required = false)
        private Integer age;

        @ToolParam(description = "模式")
        private Mode mode;

        @ToolParam(description = "重命名模式")
        private RenamedMode renamedMode;

        @ToolParam(description = "编码")
        private Code code;

        @ToolParam(description = "标签")
        private List<String> tags;
    }

    static class DemoTools {
        @ToolMethod(name = "search_user", description = "搜索用户")
        public String searchUser(
                @ToolParam(description = "查询条件") Query query,
                @ToolParam(description = "页码") int pageNo,
                @ToolParam(description = "每页数量", required = false) Integer pageSize,
                @ToolIgnore String traceId
        ) {
            return "ok";
        }
    }

    static class BadTools {
        @ToolMethod(description = "参数缺少注解")
        public void bad(
                @ToolParam(description = "正常参数") String ok,
                String missing
        ) {
        }
    }

    @Test
    void shouldParseToolMethodToFunctionTool() {
        List<Tool> tools = ToolAnalyser.addTools(new DemoTools());
        assertEquals(1, tools.size());

        Tool tool = tools.get(0);
        assertEquals(Tool.Type.FUNCTION, tool.getType());

        Function function = ((FunctionTool) tool).getFunction();
        assertNotNull(function);
        assertEquals("search_user", function.getName());
        assertEquals("搜索用户", function.getDescription());

        JSONSchema parameters = function.getParameters();
        assertNotNull(parameters);
        assertEquals(JSONSchema.JsonType.OBJECT, parameters.getType());
        assertNotNull(parameters.getProperties());

        assertEquals(
                Set.of("query", "page_no", "page_size"),
                parameters.getProperties().keySet()
        );
        assertEquals(
                Set.of("query", "page_no"),
                new HashSet<>(parameters.getRequired())
        );

        JSONSchema query = parameters.getProperties().get("query");
        assertNotNull(query);
        assertEquals(JSONSchema.JsonType.OBJECT, query.getType());
        assertEquals("查询条件", query.getDescription());
        assertNotNull(query.getProperties());

        assertEquals(
                Set.of("user_name", "age", "mode", "renamed_mode", "code", "tags"),
                query.getProperties().keySet()
        );
        assertEquals(
                Set.of("user_name", "mode", "renamed_mode", "code", "tags"),
                new HashSet<>(query.getRequired())
        );

        JSONSchema userName = query.getProperties().get("user_name");
        assertEquals(JSONSchema.JsonType.STRING, userName.getType());
        assertEquals("用户名", userName.getDescription());

        JSONSchema age = query.getProperties().get("age");
        assertEquals(JSONSchema.JsonType.INTEGER, age.getType());
        assertFalse(query.getRequired().contains("age"));

        JSONSchema pageNo = parameters.getProperties().get("page_no");
        assertEquals(JSONSchema.JsonType.INTEGER, pageNo.getType());

        JSONSchema pageSize = parameters.getProperties().get("page_size");
        assertEquals(JSONSchema.JsonType.INTEGER, pageSize.getType());
        assertFalse(parameters.getRequired().contains("page_size"));

        assertFalse(parameters.getProperties().containsKey("trace_id"));
    }

    @Test
    void shouldGenerateEnumCandidates() {
        JSONSchema schema = JSONSchema.schemaOf(Query.class, "查询条件");
        Map<String, JSONSchema> properties = schema.getProperties();
        assertNotNull(properties);

        JSONSchema mode = properties.get("mode");
        assertEquals(JSONSchema.JsonType.STRING, mode.getType());
        assertEquals(List.of("FAST", "SLOW"), mode.getEnumValues());

        JSONSchema renamedMode = properties.get("renamed_mode");
        assertEquals(JSONSchema.JsonType.STRING, renamedMode.getType());
        assertEquals(List.of("fast", "slow"), renamedMode.getEnumValues());

        JSONSchema code = properties.get("code");
        assertEquals(JSONSchema.JsonType.INTEGER, code.getType());
        assertEquals(List.of(1, 2), code.getEnumValues());

        JSONSchema tags = properties.get("tags");
        assertEquals(JSONSchema.JsonType.ARRAY, tags.getType());
        assertNotNull(tags.getItems());
        assertEquals(JSONSchema.JsonType.STRING, tags.getItems().getType());
    }

    @Test
    void shouldRejectParameterWithoutAnnotation() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> ToolAnalyser.addTools(new BadTools())
        );
        assertTrue(ex.getMessage().contains("缺少 @ToolParam"));
    }

    @Test
    void shouldSerializeToolToJson() throws Exception {
        List<Tool> tools = ToolAnalyser.addTools(new DemoTools());
        String json = JsonMapper.builder().build().writeValueAsString(tools.get(0));

        System.out.println(json);

        assertTrue(json.contains("\"name\":\"search_user\""));
        assertTrue(json.contains("\"user_name\""));
        assertTrue(json.contains("\"enum\""));
        assertTrue(json.contains("\"FAST\""));
    }
}
