package path;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import exception.JsonPathException;

public final class JsonPathSetter {

    private final Object source;

    public JsonPathSetter(Object source) {
        if (source == null) {
            throw new JsonPathException(
                    "JSON source cannot be null");
        }

        this.source = source;
    }

    // ==============================
    // SET
    // ==============================

    public void set(String path, Object value) {
        setValue(path, value);
    }

    public void setValue(String path, Object value) {
        List<String> segments = JsonPathParser.parse(path);

        Object current = source;

        for (int i = 0; i < segments.size() - 1; i++) {
            String segment = segments.get(i);
            String nextSegment = segments.get(i + 1);

            if (JsonPathSupport.isObject(current)) {

                if (!JsonPathSupport.containsKey(current, segment)
                        || JsonPathSupport.get(current, segment) == null) {

                    JsonPathSupport.put(
                            current,
                            segment,
                            createContainer(nextSegment));
                }

                current = JsonPathSupport.get(current, segment);

            } else if (JsonPathSupport.isArray(current)) {

                int size = JsonPathSupport.size(current);

                int index = validateIndex(
                        segment,
                        size);

                if (index == size) {
                    JsonPathSupport.add(
                            current,
                            createContainer(nextSegment));

                } else if (JsonPathSupport.get(current, index) == null) {
                    JsonPathSupport.set(
                            current,
                            index,
                            createContainer(nextSegment));
                }

                current = JsonPathSupport.get(current, index);

            } else {
                throw new JsonPathException(
                        "Cannot navigate path: " + path);
            }
        }

        String lastSegment = segments.getLast();

        if (JsonPathSupport.isObject(current)) {

            JsonPathSupport.put(current, lastSegment, value);

        } else if (JsonPathSupport.isArray(current)) {

            int size = JsonPathSupport.size(current);
            int position = validateIndex(lastSegment, size);

            if (position == size) {
                JsonPathSupport.add(current, value);
            } else {
                JsonPathSupport.set(current, position, value);
            }

        } else {
            throw new JsonPathException(
                    "Invalid target for path: " + path);
        }
    }

    // ==============================
    // PROPERTY
    // ==============================

    public Object setProperty(
            Map<String, Object> map,
            String key,
            Object value) {

        return map.put(key, value);
    }

    // ==============================
    // INDEX
    // ==============================

    public Object setIndex(
            List<Object> list,
            String index,
            Object value) {

        int position = validateIndex(index, list.size());

        if (position == list.size()) {
            list.add(value);
            return null;
        }

        return list.set(position, value);
    }

    // ==============================
    // CONTAINER
    // ==============================

    public Object createContainer(String nextSegment) {
        if (JsonPathParser.isIndex(nextSegment)) {
            return new ArrayList<>();
        }

        return new LinkedHashMap<String, Object>();
    }

    // ==============================
    // VALIDATE INDEX
    // ==============================

    public int validateIndex(String index, int size) {
        try {
            int position = Integer.parseInt(index);

            if (position < 0 || position > size) {
                throw new JsonPathException(
                        "Array index out of bounds: " + position);
            }

            return position;

        } catch (NumberFormatException exception) {
            throw new JsonPathException(
                    "Invalid array index: " + index,
                    exception);
        }
    }

}
