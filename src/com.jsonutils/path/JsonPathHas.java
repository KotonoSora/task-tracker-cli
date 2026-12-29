package path;

import java.util.List;

import exception.JsonPathException;

public final class JsonPathHas {

    private final Object source;

    public JsonPathHas(Object source) {
        if (source == null) {
            throw new JsonPathException(
                    "JSON source cannot be null");
        }

        this.source = source;
    }

    // ==============================
    // HAS
    // ==============================

    public boolean has(String path) {
        return hasPath(path);
    }

    // ==============================
    // HAS PATH
    // ==============================

    public boolean hasPath(String path) {
        List<String> segments = JsonPathParser.parse(path);

        Object current = source;

        for (String segment : segments) {

            if (JsonPathSupport.isObject(current)) {

                if (!JsonPathSupport.containsKey(current, segment)) {
                    return false;
                }

                current = JsonPathSupport.get(current, segment);

            } else if (JsonPathSupport.isArray(current)) {

                int index = parseIndex(segment);

                if (index >= JsonPathSupport.size(current)) {
                    return false;
                }

                current = JsonPathSupport.get(current, index);

            } else {
                return false;
            }
        }

        return true;
    }

    // ==============================
    // CONTAINS PROPERTY
    // ==============================

    public boolean containsProperty(String path) {
        List<String> segments = JsonPathParser.parse(path);

        Object parent = getParent(segments);

        String property = segments.getLast();

        if (!JsonPathSupport.isObject(parent)) {
            return false;
        }

        return JsonPathSupport.containsKey(parent, property);
    }

    // ==============================
    // CONTAINS INDEX
    // ==============================

    public boolean containsIndex(String path) {
        List<String> segments = JsonPathParser.parse(path);

        Object parent = getParent(segments);

        String index = segments.getLast();

        if (!JsonPathSupport.isArray(parent)) {
            return false;
        }

        int position = parseIndex(index);

        return position >= 0 && position < JsonPathSupport.size(parent);
    }

    // ==============================
    // HAS VALUE
    // ==============================

    public boolean hasValue(String path) {
        if (!hasPath(path)) {
            return false;
        }

        return getValue(path) != null;
    }

    // ==============================
    // GET OR DEFAULT
    // ==============================

    public Object getOrDefault(
            String path,
            Object defaultValue) {

        if (!hasPath(path)) {
            return defaultValue;
        }

        Object value = getValue(path);

        return value != null ? value : defaultValue;
    }

    // ==============================
    // INTERNAL METHODS
    // ==============================

    private Object getParent(List<String> segments) {
        Object current = source;

        for (int i = 0; i < segments.size() - 1; i++) {
            String segment = segments.get(i);

            if (JsonPathSupport.isObject(current)) {

                if (!JsonPathSupport.containsKey(current, segment)) {
                    return null;
                }

                current = JsonPathSupport.get(current, segment);

            } else if (JsonPathSupport.isArray(current)) {

                int index = parseIndex(segment);

                if (index >= JsonPathSupport.size(current)) {
                    return null;
                }

                current = JsonPathSupport.get(current, index);

            } else {
                return null;
            }

            if (current == null) {
                return null;
            }
        }

        return current;
    }

    private Object getValue(String path) {
        Object current = source;

        for (String segment : JsonPathParser.parse(path)) {

            if (JsonPathSupport.isObject(current)) {
                current = JsonPathSupport.get(current, segment);

            } else if (JsonPathSupport.isArray(current)) {
                int index = parseIndex(segment);

                if (index >= JsonPathSupport.size(current)) {
                    return null;
                }

                current = JsonPathSupport.get(current, index);

            } else {
                return null;
            }
        }

        return current;
    }

    private int parseIndex(String index) {
        try {
            int position = Integer.parseInt(index);

            if (position < 0) {
                throw new JsonPathException(
                        "Invalid array index: " + index);
            }

            return position;

        } catch (NumberFormatException exception) {
            throw new JsonPathException(
                    "Invalid array index: " + index,
                    exception);
        }
    }

}
