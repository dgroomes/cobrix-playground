package dgroomes;

import scala.collection.Seq;
import za.co.absa.cobrix.cobol.parser.Copybook;
import za.co.absa.cobrix.cobol.parser.ast.Group;
import za.co.absa.cobrix.cobol.parser.ast.Primitive;
import za.co.absa.cobrix.cobol.parser.ast.Statement;

import java.util.ArrayList;

/**
 * Turns one record's bytes into a JSON object shaped like the copybook: groups nest, REDEFINES views appear side by
 * side (it is the reader's job to know which view is valid), and fields past the end of a short record are null.
 * An optional {@link SegmentFilter} drops the REDEFINES views that the record's discriminator rules out.
 */
final class Jsonifier {

    static String toJson(Copybook copybook, byte[] record) {
        return toJson(copybook, record, null);
    }

    static String toJson(Copybook copybook, byte[] record, SegmentFilter filter) {
        var roots = copybook.getRootRecords();
        if (roots.size() == 1 && roots.apply(0) instanceof Group group) {
            return objectOf(group.children(), record, filter);
        }
        return objectOf(roots, record, filter);
    }

    private static String objectOf(Seq<Statement> statements, byte[] record, SegmentFilter filter) {
        var fields = new ArrayList<String>();
        for (var i = 0; i < statements.size(); i++) {
            var statement = statements.apply(i);
            if (statement.isFiller()) {
                continue;
            }
            if (filter != null && !filter.keeps(statement.name(), record)) {
                continue;
            }
            fields.add("\"" + statement.name() + "\":" + valueOf(statement, record, filter));
        }
        return "{" + String.join(",", fields) + "}";
    }

    private static String valueOf(Statement statement, byte[] record, SegmentFilter filter) {
        if (statement instanceof Group group) {
            return objectOf(group.children(), record, filter);
        }
        var primitive = (Primitive) statement;
        var props = primitive.binaryProperties();
        if (props.offset() + props.dataSize() > record.length) {
            return "null";
        }
        return jsonValue(Copybook.extractPrimitiveField(primitive, record, 0));
    }

    private static String jsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        var text = value.toString().trim();
        var escaped = new StringBuilder("\"");
        for (var i = 0; i < text.length(); i++) {
            var c = text.charAt(i);
            switch (c) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                default -> {
                    if (c < 0x20) {
                        escaped.append("\\u%04x".formatted((int) c));
                    } else {
                        escaped.append(c);
                    }
                }
            }
        }
        return escaped.append('"').toString();
    }
}
