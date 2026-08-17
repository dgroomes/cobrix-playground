package dgroomes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scala.collection.Seq;
import za.co.absa.cobrix.cobol.parser.Copybook;
import za.co.absa.cobrix.cobol.parser.ast.Group;
import za.co.absa.cobrix.cobol.parser.ast.Primitive;
import za.co.absa.cobrix.cobol.parser.ast.Statement;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) throws Exception {
        var copybook = Copybooks.parseAscii(Files.readString(Path.of("customer.cpy")));
        var data = Files.readAllBytes(Path.of(".local/customers.dat"));
        var recordSize = copybook.getRecordSize();

        log.info("record size {} bytes, {} records", recordSize, data.length / recordSize);

        var recordNumber = 1;
        for (var offset = 0; offset + recordSize <= data.length; offset += recordSize) {
            var record = Arrays.copyOfRange(data, offset, offset + recordSize);
            log.info("record {}", recordNumber);
            walkAll(copybook, copybook.getRootRecords(), record);
            recordNumber++;
        }
    }

    private static void walk(Copybook copybook, Statement statement, byte[] record) {
        if (statement instanceof Primitive primitive) {
            var props = primitive.binaryProperties();
            var start = props.offset();
            var size = props.dataSize();
            var raw = hex(record, start, size);
            var value = copybook.getFieldValueByName(primitive.name(), record, 0);
            log.info("  {}  bytes {}-{}  {}  {}", primitive.name(), start + 1, start + size, raw, value);
        } else if (statement instanceof Group group) {
            walkAll(copybook, group.children(), record);
        }
    }

    private static void walkAll(Copybook copybook, Seq<Statement> statements, byte[] record) {
        for (var i = 0; i < statements.size(); i++) {
            walk(copybook, statements.apply(i), record);
        }
    }

    private static String hex(byte[] record, int offset, int size) {
        var text = new StringBuilder();
        for (var i = 0; i < size; i++) {
            if (i > 0) {
                text.append(' ');
            }
            text.append(String.format("%02x", record[offset + i]));
        }
        return text.toString();
    }
}
