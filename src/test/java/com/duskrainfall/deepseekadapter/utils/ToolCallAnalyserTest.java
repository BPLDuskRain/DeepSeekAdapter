package com.duskrainfall.deepseekadapter.utils;

import com.duskrainfall.deepseekadapter.annotation.ToolMethod;
import com.duskrainfall.deepseekadapter.annotation.ToolParam;
import com.duskrainfall.deepseekadapter.chatcompletions.function.ModelCalledFunction;
import com.duskrainfall.deepseekadapter.chatcompletions.tool.Tool;
import com.duskrainfall.deepseekadapter.chatcompletions.toolcall.ModelToolCall;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ToolCallAnalyserTest {

    static class DemoTools {
        @ToolMethod(name = "echo", description = "回声")
        public String echo(@ToolParam(description = "内容") String text) {
            return "echo:" + text;
        }

        @ToolMethod(name = "opt", description = "可选参数")
        public String opt(@ToolParam(description = "可空", required = false) String value) {
            return value == null ? "empty" : value;
        }

        @ToolMethod(name = "sum", description = "求和")
        public int sum(@ToolParam(description = "a") int a,
                       @ToolParam(description = "b") int b) {
            return a + b;
        }

        @ToolMethod(name = "boom", description = "抛异常")
        public String boom(@ToolParam(description = "内容") String text) {
            throw new IllegalStateException("boom!");
        }
    }

    private FunctionContainer container;
    private ToolCallAnalyser analyser;

    @BeforeEach
    void setUp() {
        container = new FunctionContainer();
        new ToolAnalyser(container).addTools(new DemoTools());
        analyser = new ToolCallAnalyser(container);
    }

    private static ModelToolCall call(String id, String name, String arguments) {
        ModelCalledFunction function = new ModelCalledFunction();
        function.setName(name);
        function.setArguments(arguments);

        ModelToolCall call = new ModelToolCall();
        call.setId(id);
        call.setType(Tool.Type.FUNCTION);
        call.setFunction(function);
        return call;
    }

    @Test
    void shouldExecuteAndReturnRawStringResult() {
        Map<String, String> results = analyser.execute(List.of(call("c1", "echo", "{\"text\":\"hi\"}")));
        assertEquals("echo:hi", results.get("c1"));
    }

    @Test
    void shouldSerializeNonStringResultAsJson() {
        Map<String, String> results = analyser.execute(List.of(call("c1", "sum", "{\"a\":1,\"b\":2}")));
        assertEquals("3", results.get("c1"));
    }

    @Test
    void shouldPassNullForOmittedOptionalArgument() {
        Map<String, String> results = analyser.execute(List.of(call("c1", "opt", "{}")));
        assertEquals("empty", results.get("c1"));
    }

    @Test
    void shouldTreatBlankArgumentsAsEmptyObject() {
        Map<String, String> results = analyser.execute(List.of(call("c1", "opt", "   ")));
        assertEquals("empty", results.get("c1"));
    }

    @Test
    void shouldDegradeUnknownFunction() {
        String json = analyser.execute(List.of(call("c1", "nope", "{}"))).get("c1");
        assertTrue(json.contains("\"error\""), json);
        assertTrue(json.contains("No such function: nope"), json);
    }

    @Test
    void shouldDegradeMissingRequiredArgument() {
        String json = analyser.execute(List.of(call("c1", "echo", "{}"))).get("c1");
        assertTrue(json.contains("Invalid arguments"), json);
        assertTrue(json.contains("text"), json);
    }

    @Test
    void shouldDegradeMalformedArguments() {
        String json = analyser.execute(List.of(call("c1", "echo", "{oops"))).get("c1");
        assertTrue(json.contains("Invalid arguments"), json);
    }

    @Test
    void shouldDegradeExecutionFailureWithUnwrappedCause() {
        String json = analyser.execute(List.of(call("c1", "boom", "{\"text\":\"x\"}"))).get("c1");
        assertTrue(json.contains("Execution failed"), json);
        assertTrue(json.contains("boom!"), json);
    }

    @Test
    void shouldReturnOneResultPerCallInOrder() {
        Map<String, String> results = analyser.execute(List.of(
                call("c1", "echo", "{\"text\":\"hi\"}"),
                call("c2", "nope", "{}"),
                call("c3", "boom", "{\"text\":\"x\"}")
        ));

        assertEquals(List.of("c1", "c2", "c3"), new ArrayList<>(results.keySet()));
        assertEquals("echo:hi", results.get("c1"));
        assertTrue(results.get("c2").contains("\"error\""), results.get("c2"));
        assertTrue(results.get("c3").contains("\"error\""), results.get("c3"));
    }

    @Test
    void shouldDegradeUnsupportedToolType() {
        ModelToolCall call = call("c1", "echo", "{}");
        call.setType(Tool.Type.DEEPSEEK_WEB_SEARCH);

        String json = analyser.execute(List.of(call)).get("c1");
        assertTrue(json.contains("Unsupported tool call type"), json);
    }

    @Test
    void shouldRejectEmptyOrNullCalls() {
        assertThrows(IllegalArgumentException.class, () -> analyser.execute(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> analyser.execute((List<ModelToolCall>) null));
    }

    @Test
    void shouldRejectNullElement() {
        List<ModelToolCall> calls = new ArrayList<>();
        calls.add(null);
        assertThrows(IllegalArgumentException.class, () -> analyser.execute(calls));
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class,
                () -> analyser.execute(List.of(call(null, "echo", "{\"text\":\"a\"}"))));
    }

    @Test
    void shouldRejectDuplicateId() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> analyser.execute(List.of(
                        call("dup", "echo", "{\"text\":\"a\"}"),
                        call("dup", "echo", "{\"text\":\"b\"}")
                )));
        assertTrue(e.getMessage().contains("dup"), e.getMessage());
    }

    @Test
    void shouldRejectWhenNoToolsRegistered() {
        ToolCallAnalyser empty = new ToolCallAnalyser(new FunctionContainer());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> empty.execute(List.of(call("c1", "echo", "{\"text\":\"a\"}"))));
        assertTrue(e.getMessage().contains("No tools registered"), e.getMessage());
    }
}