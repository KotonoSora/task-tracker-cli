package path;

import java.util.List;
import java.util.Map;

import array.JsonArray;
import exception.JsonPathException;
import object.JsonObject;

final class JsonPathSupport {

    private JsonPathSupport() {
    }

    static boolean isObject(Object value) {
        return value instanceof Map<?, ?> || value instanceof JsonObject;
    }

    static boolean isArray(Object value) {
        return value instanceof List<?> || value instanceof JsonArray;
    }

    static boolean containsKey(Object object, String key) {
        if (object instanceof JsonObject json) {
            return json.containsKey(key);
        }

        if (object instanceof Map<?, ?> map) {
            return map.containsKey(key);
        }

        return false;
    }

    static Object get(Object object, String key) {
        if (object instanceof JsonObject json) {
            return json.get(key);
        }

        if (object instanceof Map<?, ?> map) {
            return map.get(key);
        }

        throw new JsonPathException("Target is not a JSON object");
    }

    static void put(Object object, String key, Object value) {
        if (object instanceof JsonObject json) {
            json.put(key, value);
            return;
        }

        if (object instanceof Map<?, ?> map) {
            castMap(map).put(key, value);
            return;
        }

        throw new JsonPathException("Target is not a JSON object");
    }

    static Object remove(Object object, String key) {
        if (object instanceof JsonObject json) {
            if (!json.containsKey(key)) {
                throw new JsonPathException("Property not found: " + key);
            }

            return json.remove(key);
        }

        if (object instanceof Map<?, ?> map) {
            if (!map.containsKey(key)) {
                throw new JsonPathException("Property not found: " + key);
            }

            return map.remove(key);
        }

        throw new JsonPathException("Target is not a JSON object");
    }

    static int size(Object value) {
        if (value instanceof JsonArray array) {
            return array.size();
        }

        if (value instanceof List<?> list) {
            return list.size();
        }

        throw new JsonPathException("Target is not a JSON array");
    }

    static Object get(Object array, int index) {
        if (array instanceof JsonArray json) {
            return json.get(index);
        }

        if (array instanceof List<?> list) {
            return list.get(index);
        }

        throw new JsonPathException("Target is not a JSON array");
    }

    static void set(Object array, int index, Object value) {
        if (array instanceof JsonArray json) {
            json.set(index, value);
            return;
        }

        if (array instanceof List<?> list) {
            castList(list).set(index, value);
            return;
        }

        throw new JsonPathException("Target is not a JSON array");
    }

    static void add(Object array, Object value) {
        if (array instanceof JsonArray json) {
            json.add(value);
            return;
        }

        if (array instanceof List<?> list) {
            castList(list).add(value);
            return;
        }

        throw new JsonPathException("Target is not a JSON array");
    }

    static Object removeAt(Object array, int index) {
        if (array instanceof JsonArray json) {
            return json.remove(index);
        }

        if (array instanceof List<?> list) {
            return list.remove(index);
        }

        throw new JsonPathException("Target is not a JSON array");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Map<?, ?> map) {
        for (Object key : map.keySet()) {
            if (!(key instanceof String)) {
                throw new JsonPathException(
                        "JSON object contains a non-string key");
            }
        }

        return (Map<String, Object>) map;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> castList(List<?> list) {
        return (List<Object>) list;
    }
}
