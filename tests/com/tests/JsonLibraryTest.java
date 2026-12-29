package com.tests;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import array.JsonArray;
import cli.TerminalText;
import converter.JsonConverter;
import exception.JsonFormatException;
import exception.JsonPathException;
import exception.JsonParserException;
import exception.JsonSerializationException;
import exception.JsonSyntaxException;
import formatter.JsonFormatOptions;
import formatter.JsonFormatStyle;
import formatter.JsonFormatter;
import formatter.UnicodePolicy;
import object.JsonObject;
import parser.DuplicateKeyPolicy;
import parser.JsonParser;
import path.JsonPath;
import serializer.JsonSerializer;

import static com.tests.TestAssert.*;

final class JsonLibraryTest {

    private JsonLibraryTest() {
    }

    static void testParserMapsJsonTypes() {
        Object root = new JsonParser(
                "{\"a\":1,\"b\":[true,null,\"x\"],\"c\":1.5}").parse();

        assertTrue(root instanceof JsonObject, "root is JsonObject");
        JsonObject object = (JsonObject) root;
        assertEquals(new BigDecimal("1"), object.get("a"), "number as BigDecimal");
        assertEquals(new BigDecimal("1.5"), object.get("c"), "decimal as BigDecimal");

        assertTrue(object.get("b") instanceof JsonArray, "array type");
        JsonArray array = (JsonArray) object.get("b");
        assertEquals(3, array.size(), "array size");
        assertEquals(Boolean.TRUE, array.get(0), "boolean value");
        assertEquals(null, array.get(1), "null value");
        assertEquals("x", array.get(2), "string value");
    }

    static void testParserDuplicateKeyPolicies() {
        String json = "{\"a\":1,\"a\":2}";

        assertThrows(
                JsonSyntaxException.class,
                () -> new JsonParser(json).parse(),
                "default rejects duplicate keys");

        JsonObject keepFirst = (JsonObject) new JsonParser(
                json, DuplicateKeyPolicy.KEEP_FIRST).parse();
        assertEquals(new BigDecimal("1"), keepFirst.get("a"), "keep first");

        JsonObject keepLast = (JsonObject) new JsonParser(
                json, DuplicateKeyPolicy.KEEP_LAST).parse();
        assertEquals(new BigDecimal("2"), keepLast.get("a"), "keep last");
    }

    static void testParserDepthLimit() {
        String allowed = "[".repeat(256) + "]".repeat(256);
        assertTrue(new JsonParser(allowed).parse() instanceof JsonArray, "depth 256 allowed");

        String tooDeep = "[".repeat(257) + "]".repeat(257);
        Throwable error = assertThrows(
                JsonSyntaxException.class,
                () -> new JsonParser(tooDeep).parse(),
                "depth 257 rejected");
        assertContains(
                error.getMessage(),
                "Maximum JSON nesting depth exceeded",
                "depth error message");
    }

    static void testSerializerSupportsMapAndStructures() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", "Ada");
        map.put("nums", List.of(1, 2, 3));

        JsonSerializer serializer = new JsonSerializer();
        assertEquals(
                "{\"name\":\"Ada\",\"nums\":[1,2,3]}",
                serializer.serializer(map, JsonFormatStyle.COMPACT),
                "map serialization");

        JsonObject object = JsonObject.createObject();
        object.put("ok", true);
        JsonArray array = JsonArray.createArray();
        array.add("x");
        assertEquals(
                "[\"x\"]",
                serializer.serializer(array, JsonFormatStyle.COMPACT),
                "json array serialization");
        assertEquals(
                "{\"ok\":true}",
                serializer.serializer(object, JsonFormatStyle.COMPACT),
                "json object serialization");
        assertEquals(
                "{\"ok\":true}",
                serializer.serializerObject(object).replaceAll("\\s", ""),
                "serializerObject returns output");
    }

    static void testSerializerRejectsCircularNonFiniteAndBadKeys() {
        JsonSerializer serializer = new JsonSerializer();
        Map<String, Object> cyclic = new LinkedHashMap<>();
        cyclic.put("self", cyclic);

        Throwable circular = assertThrows(
                JsonSerializationException.class,
                () -> serializer.serializer(cyclic),
                "circular map");
        assertContains(circular.getMessage(), "Circular reference", "circular message");

        assertThrows(
                JsonSerializationException.class,
                () -> serializer.serializer(Map.of("x", Double.NaN)),
                "NaN rejected");
        assertThrows(
                JsonSerializationException.class,
                () -> serializer.serializer(Map.of("x", Float.POSITIVE_INFINITY)),
                "Infinity rejected");

        Map<Object, Object> badKey = new LinkedHashMap<>();
        badKey.put(1, "x");
        Throwable keyError = assertThrows(
                JsonSerializationException.class,
                () -> serializer.serializer(badKey),
                "non-string map key");
        assertContains(keyError.getMessage(), "JSON object key must be a String", "key message");
        assertThrows(
                JsonSerializationException.class,
                () -> serializer.serializer(new Object()),
                "unsupported type");
    }

    static void testFormatterEscapingValidationAndOptions() {
        JsonFormatOptions options = JsonFormatOptions.builder()
                .unicodePolicy(UnicodePolicy.ESCAPE_NON_ASCII)
                .build();
        String escaped = new JsonFormatter(options).escapeString("é\n\"");
        assertEquals(
                "\"\\u00e9\\n\\\"\"",
                escaped,
                "unicode/newline/quote escaping");

        JsonFormatter formatter = new JsonFormatter();
        assertThrows(
                JsonFormatException.class,
                () -> formatter.prettyPrint("{\"a\" 1}"),
                "invalid JSON rejected");
        assertEquals(
                "{\"a\":1,\"b\":[1,2]}",
                formatter.minify("{ \"a\" : 1, \"b\" : [1, 2] }"),
                "compact formatting");
        assertContains(
                formatter.prettyPrint("{\"a\":1}"),
                "\n",
                "pretty formatting has newline");
        assertContains(
                formatter.formatGenerated("{\"a\":1}", JsonFormatStyle.PRETTY),
                "\"a\": 1",
                "generated formatting");

        JsonFormatter noInline = new JsonFormatter(
                JsonFormatOptions.builder()
                        .emptyContainerInline(false)
                        .build());
        String expanded = noInline.prettyPrint("{\"a\":{}}");
        assertNotContains(expanded, "{}", "empty container not inline");
        assertContains(expanded, "\"a\": {", "empty container opening");
        assertContains(expanded, "\n    }\n}", "empty container close indent");
    }

    static void testJsonPathWorksWithParsedObjects() {
        Object data = new JsonParser(
                "{\"tasks\":[{\"id\":1,\"status\":\"todo\",\"tags\":[\"a\"]}]}").parse();
        JsonPath path = new JsonPath(data);

        assertEquals(1, path.getter().getInteger("tasks[0].id"), "get integer");
        assertEquals("todo", path.getter().getString("tasks[0].status"), "get string");
        assertEquals("a", path.getter().getString("tasks[0].tags[0]"), "get array item");
        assertEquals(1, path.getter().getLength("tasks"), "get length");
        assertEquals(1, path.getter().getList("tasks").size(), "get list");
        assertEquals(3, path.getter().getMap("tasks[0]").size(), "get map");
        assertFalse(path.getter().exists("tasks[1]"), "missing path exists false");
        assertTrue(path.has().hasPath("tasks[0].id"), "has path true");
        assertTrue(path.has().hasValue("tasks[0].id"), "has value true");

        path.setter().set("tasks[0].status", "done");
        assertEquals("done", path.getter().getString("tasks[0].status"), "set existing");
        path.setter().set("tasks[1].id", 2);
        assertEquals(2, path.getter().getInteger("tasks[1].id"), "set array append");
        path.setter().set("settings.theme.color", "dark");
        assertEquals("dark", path.getter().getString("settings.theme.color"), "set nested create");

        assertEquals("done", path.remove().remove("tasks[0].status"), "remove property");
        assertFalse(path.getter().exists("tasks[0].status"), "removed path missing");
        assertFalse(path.remove().removeIfExists("tasks[0].status"), "removeIfExists false");
        assertEquals(
                "dark",
                path.has().getOrDefault("settings.theme.color", "none"),
                "getOrDefault existing");
        assertEquals(
                "none",
                path.has().getOrDefault("settings.theme.missing", "none"),
                "getOrDefault missing");

        assertThrows(
                JsonPathException.class,
                () -> path.getter().getString("tasks[0].missing"),
                "missing path error");
        assertThrows(
                JsonPathException.class,
                () -> new JsonPath(null),
                "null path source");
    }

    static void testNumericEdgeCases() {
        MyAssertions.assertFiniteNumberChecks();
    }

    static void testConverterConversions() {
        JsonConverter converter = new JsonConverter();

        assertEquals(42, converter.toInteger("42"), "toInteger string");
        assertEquals(1, converter.toInteger(true), "toInteger boolean");
        assertEquals(2, converter.toInteger(new BigDecimal("2")), "toInteger decimal");
        assertThrows(
                IllegalArgumentException.class,
                () -> converter.toInteger("1.5"),
                "non-integral conversion rejected");

        assertEquals(3.14, converter.toDouble("3.14"), "toDouble string");
        assertThrows(
                IllegalArgumentException.class,
                () -> converter.toDouble("NaN"),
                "toDouble string NaN rejected");
        assertThrows(
                IllegalArgumentException.class,
                () -> converter.toDouble(Double.NaN),
                "toDouble Number NaN rejected");
        assertThrows(
                IllegalArgumentException.class,
                () -> converter.toDouble(Float.POSITIVE_INFINITY),
                "toDouble Number infinity rejected");

        JsonObject object = JsonObject.createObject();
        object.put("id", 1);
        assertEquals(1, converter.toMap(object).get("id"), "toMap");

        JsonArray array = JsonArray.createArray();
        array.add("a");
        assertEquals(List.of("a"), converter.toList(array), "toList");
        assertTrue(converter.toConvert(object) instanceof Map<?, ?>, "toConvert map");
    }

    static void testTerminalTextSanitization() {
        String malicious = "a\u001b[31m\n\u202eZ";
        assertEquals(
                "a\\u001b[31m\\u000a\\u202eZ",
                TerminalText.sanitize(malicious),
                "sanitize escapes controls/format");
        assertEquals(
                "line1\nline2\\u001b",
                TerminalText.sanitizeMessage("line1\nline2\u001b"),
                "sanitizeMessage keeps newline");
        assertEquals("", TerminalText.sanitize(null), "sanitize null");
        assertEquals("normal", TerminalText.sanitize("normal"), "sanitize normal text");
    }

    private static final class MyAssertions {

        private MyAssertions() {
        }

        static void assertFiniteNumberChecks() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("x", Double.NaN);
            map.put("y", Float.POSITIVE_INFINITY);
            JsonPath path = new JsonPath(map);

            assertThrows(
                    JsonPathException.class,
                    () -> path.getter().getDouble("x"),
                    "getDouble NaN rejected");
            assertThrows(
                    JsonPathException.class,
                    () -> path.getter().getFloat("y"),
                    "getFloat infinity rejected");
            assertThrows(
                    JsonPathException.class,
                    () -> path.getter().getInteger("x"),
                    "getInteger NaN rejected");
            assertThrows(
                    JsonPathException.class,
                    () -> path.getter().getBigDecimal("y"),
                    "getBigDecimal infinity rejected");
        }
    }
}
