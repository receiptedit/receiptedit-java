package com.receiptedit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Typed, forgiving reads from a parsed JSON object. Missing or wrong-typed fields give defaults. */
final class Fields {
    private final Map<String, Object> map;

    Fields(Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        if (value instanceof Map) {
            for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
                m.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        this.map = Collections.unmodifiableMap(m);
    }

    Map<String, Object> raw() {
        return map;
    }

    String string(String key) {
        Object v = map.get(key);
        return v instanceof String ? (String) v : "";
    }

    String optString(String key) {
        Object v = map.get(key);
        return v instanceof String ? (String) v : null;
    }

    double number(String key) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).doubleValue() : 0;
    }

    Double optNumber(String key) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).doubleValue() : null;
    }

    Integer optInt(String key) {
        Object v = map.get(key);
        return v instanceof Number ? ((Number) v).intValue() : null;
    }

    boolean bool(String key) {
        return Boolean.TRUE.equals(map.get(key));
    }

    Fields object(String key) {
        return new Fields(map.get(key));
    }

    <T> List<T> list(String key, Function<Object, T> convert) {
        Object v = map.get(key);
        if (!(v instanceof List)) {
            return Collections.emptyList();
        }
        List<T> out = new ArrayList<>();
        for (Object item : (List<?>) v) {
            out.add(convert.apply(item));
        }
        return Collections.unmodifiableList(out);
    }

    List<String> strings(String key) {
        return list(key, o -> o instanceof String ? (String) o : String.valueOf(o));
    }
}
