package dgroomes;

import za.co.absa.cobrix.cobol.parser.Copybook;
import za.co.absa.cobrix.cobol.parser.ast.Primitive;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Decides which REDEFINES views to keep, based on a discriminator field. The mapping is caller-provided: group name to
 * accepted discriminator values. A mapped group is omitted from the JSON unless the record's discriminator matches.
 * Unmapped statements always pass.
 */
final class SegmentFilter {

    private final Primitive field;
    private final Map<String, Set<String>> groupToValues = new HashMap<>();

    SegmentFilter(Copybook copybook, String fieldName, List<String> mappings) {
        if (!(copybook.getFieldByName(normalize(fieldName)) instanceof Primitive primitive)) {
            throw new IllegalArgumentException("Segment field %s is a group, not a primitive field.".formatted(fieldName));
        }
        this.field = primitive;
        for (var mapping : mappings) {
            var parts = mapping.split("=", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Segment mapping '%s' is not in GROUP=VALUE form.".formatted(mapping));
            }
            groupToValues.computeIfAbsent(normalize(parts[0]), k -> new HashSet<>()).add(parts[1]);
        }
    }

    boolean keeps(String name, byte[] record) {
        var values = groupToValues.get(name);
        if (values == null) {
            return true;
        }
        var props = field.binaryProperties();
        if (props.offset() + props.dataSize() > record.length) {
            return false;
        }
        var value = Copybook.extractPrimitiveField(field, record, 0);
        return value != null && values.contains(value.toString().trim());
    }

    private static String normalize(String name) {
        return name.replace('-', '_').toUpperCase();
    }
}
