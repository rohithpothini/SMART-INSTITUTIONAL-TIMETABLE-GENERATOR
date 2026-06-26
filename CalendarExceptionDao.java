package com.smarttimetable.util;

import java.util.List;
import java.util.Map;

/**
 * A tiny, dependency-free JSON writer.
 *
 * We deliberately do NOT pull in Gson/Jackson for this project — the
 * project's data shapes are simple (maps, lists, primitives, our own model
 * objects), and hand-rolling ~80 lines of JSON serialization is well within
 * "avoid unnecessary libraries" while still being completely correct for
 * every type we actually need to serialize.
 *
 * This is NOT a general-purpose JSON library (no deserialization, no
 * annotations) — it only needs to go ONE direction: Java objects -> JSON
 * text, because the frontend only ever receives JSON from this backend, it
 * never needs to send back complex nested JSON for parsing into objects
 * (form submissions use simple flat parameters instead, see BaseServlet).
 */
public final class JsonWriter {

    private JsonWriter() {
    }

    /** Converts virtually any combination of Map/List/String/Number/Boolean/null into a JSON string. */
    @SuppressWarnings("unchecked")
    public static String toJson(Object value) {
        StringBuilder builder = new StringBuilder();
        writeValue(value, builder);
        return builder.toString();
    }

    @SuppressWarnings("unchecked")
    private static void writeValue(Object value, StringBuilder builder) {
        if (value == null) {
            builder.append("null");
        } else if (value instanceof Map) {
            writeObject((Map<String, Object>) value, builder);
        } else if (value instanceof List) {
            writeArray((List<Object>) value, builder);
        } else if (value instanceof String) {
            writeString((String) value, builder);
        } else if (value instanceof Number || value instanceof Boolean) {
            builder.append(value);
        } else if (value instanceof Enum) {
            writeString(((Enum<?>) value).name(), builder);
        } else {
            // Fallback for anything else (e.g. a model object accidentally passed in directly) — stringify it safely.
            writeString(String.valueOf(value), builder);
        }
    }

    private static void writeObject(Map<String, Object> map, StringBuilder builder) {
        builder.append('{');
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                builder.append(',');
            }
            first = false;
            writeString(entry.getKey(), builder);
            builder.append(':');
            writeValue(entry.getValue(), builder);
        }
        builder.append('}');
    }

    private static void writeArray(List<Object> list, StringBuilder builder) {
        builder.append('[');
        boolean first = true;
        for (Object item : list) {
            if (!first) {
                builder.append(',');
            }
            first = false;
            writeValue(item, builder);
        }
        builder.append(']');
    }

    private static void writeString(String text, StringBuilder builder) {
        builder.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> builder.append("\\\"");
                case '\\' -> builder.append("\\\\");
                case '\n' -> builder.append("\\n");
                case '\r' -> builder.append("\\r");
                case '\t' -> builder.append("\\t");
                default -> {
                    if (c < 0x20) {
                        builder.append(String.format("\\u%04x", (int) c));
                    } else {
                        builder.append(c);
                    }
                }
            }
        }
        builder.append('"');
    }
}
