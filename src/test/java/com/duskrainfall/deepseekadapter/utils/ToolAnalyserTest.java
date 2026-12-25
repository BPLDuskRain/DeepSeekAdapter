package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.annotation.ToolMethod;
import com.duskrainfall.deepseekadapter.annotation.ToolParam;
import com.duskrainfall.deepseekadapter.chatcompletions.function.Function;
import com.duskrainfall.deepseekadapter.chatcompletions.function.JSONSchema;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.FunctionTool;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;
import com.fasterxml.jackson.annotation.JsonValue;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ToolAnalyserTest {

    enum Mode { FAST, SLOW }

    enum Code {
        A(1), B(2);

        private final int code;
        Code(int code) { this.code = code; }

        @JsonValue
        public int getCode() { return code; }
    }

    static class Query {
        @ToolParam(description = "用户名")
        private String userName;

        @ToolParam(description = "年龄", required = false)
        private Integer age;

        @ToolParam(description = "模式")
        private Mode mode;

        @ToolParam(description = "编码")
        private Code code;

        @ToolParam(description = "标签")
        private List<String> tags;
    }

    static class DemoTools {
        @ToolMethod(name = "search_user", description = "搜索用户")
        public String searchUser(@ToolParam(description = "查询条件") Query query,
                                 @ToolParam(description = "页码") int pageNo,
                                 @ToolParam(description = "每页数量", required = false) Integer pageSize) {
            return "ok";
        }
    }

    static class SameNameTools {
        @ToolMethod(name = "search_user", description = "重名工具")
        public String other(@ToolParam(description = "x") String x) {
            return x;
        }
    }

    static class BadTools {
        @ToolMethod(description = "参数缺少注解")
        public void bad(@ToolParam(description = "正常参数") String ok, String missing) {
        }
    }

    @Test
    void shouldParseToolMethodToFunctionTool() {
        FunctionContainer container = new FunctionContainer();
        List<Tool> tools = new ToolAnalyser(container).addTools(new DemoTools());

        assertEquals(1, tools.size());
        assertEquals(Tool.Type.FUNCTION, tools.get(0).getType());

        Function function = ((FunctionTool) tools.get(0)).getFunction();
        assertNotNull(function);
        assertEquals("search_user", function.getName());
        assertEquals("搜索用户", function.getDescription());

        JSONSchema parameters = function.getParameters();
        assertNotNull(parameters);
        assertEquals(JSONSchema.JsonType.OBJECT, parameters.getType());
        assertEquals(Set.of("query", "pageNo", "pageSize"), parameters.getProperties().keySet());
        assertEquals(Set.of("query", "pageNo"), new HashSet<>(parameters.getRequired()));

        JSONSchema query = parameters.getProperties().get("query");
        assertNotNull(query);
        assertEquals(JSONSchema.JsonType.OBJECT, query.getType());
        assertEquals("查询条件", query.getDescription());
        assertEquals(Set.of("userName", "age", "mode", "code", "tags"), query.getProperties().keySet());
        assertEquals(Set.of("userName", "mode", "code", "tags"), new HashSet<>(query.getRequired()));

        assertEquals(JSONSchema.JsonType.STRING, query.getProperties().get("userName").getType());
        assertEquals(JSONSchema.JsonType.INTEGER, query.getProperties().get("age").getType());
        assertEquals(List.of("FAST", "SLOW"), query.getProperties().get("mode").getEnumValues());
        assertEquals(List.of(1, 2), query.getProperties().get("code").getEnumValues());

        JSONSchema tags = query.getProperties().get("tags");
        assertEquals(JSONSchema.JsonType.ARRAY, tags.getType());
        assertEquals(JSONSchema.JsonType.STRING, tags.getItems().getType());

        assertNotNull(container.getFunction("search_user"));
    }

    @Test
    void shouldBeIdempotentForSameMethod() {
        ToolAnalyser analyser = new ToolAnalyser(new FunctionContainer());
        List<Tool> tools = new ArrayList<>();

        analyser.addTools(new DemoTools(), tools);
        analyser.addTools(new DemoTools(), tools);

        assertEquals(1, tools.size());
    }

    @Test
    void shouldRejectConflictingToolName() {
        ToolAnalyser analyser = new ToolAnalyser(new FunctionContainer());
        analyser.addTools(new DemoTools());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> analyser.addTools(new SameNameTools()));
        assertTrue(e.getMessage().contains("search_user"), e.getMessage());
    }

    @Test
    void shouldRejectParameterWithoutToolParam() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new ToolAnalyser(new FunctionContainer()).addTools(new BadTools()));
        assertTrue(e.getMessage().contains("缺少 @ToolParam"), e.getMessage());
    }

    @Test
    void shouldRejectNullBean() {
        ToolAnalyser analyser = new ToolAnalyser(new FunctionContainer());
        assertThrows(IllegalArgumentException.class, () -> analyser.addTools((Object) null));
    }

    @Test
    void shouldClearRegisteredFunctions() {
        FunctionContainer container = new FunctionContainer();
        ToolAnalyser analyser = new ToolAnalyser(container);

        analyser.addTools(new DemoTools());
        assertFalse(container.isEmpty());

        container.clear();
        assertTrue(container.isEmpty());
        assertNull(container.getFunction("search_user"));

        assertEquals(1, analyser.addTools(new DemoTools()).size());
    }

    @Test
    void shouldSerializeToolToJsonWithCamelCaseParamNames() {
        List<Tool> tools = new ToolAnalyser(new FunctionContainer()).addTools(new DemoTools());

        String json = JsonMapper.builder()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .build()
                .writeValueAsString(tools.get(0));

        assertTrue(json.contains("\"name\":\"search_user\""));
        assertTrue(json.contains("\"userName\""));
        assertTrue(json.contains("\"pageNo\""));
        assertTrue(json.contains("\"pageSize\""));
        assertFalse(json.contains("\"user_name\""));
        assertFalse(json.contains("\"page_no\""));
        assertTrue(json.contains("\"enum\""));
        assertTrue(json.contains("\"FAST\""));
    }
}