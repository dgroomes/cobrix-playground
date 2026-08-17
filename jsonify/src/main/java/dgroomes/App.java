package dgroomes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Set;

public class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) throws Exception {
        var format = "f";
        var rdwAdjustment = 0;
        String segmentField = null;
        var segmentMappings = new ArrayList<String>();
        var positional = new ArrayList<String>();

        for (var arg : args) {
            if (arg.startsWith("--format=")) {
                format = arg.substring("--format=".length());
            } else if (arg.startsWith("--rdw-adjustment=")) {
                rdwAdjustment = Integer.parseInt(arg.substring("--rdw-adjustment=".length()));
            } else if (arg.startsWith("--segment-field=")) {
                segmentField = arg.substring("--segment-field=".length());
            } else if (arg.startsWith("--segment-map=")) {
                segmentMappings.add(arg.substring("--segment-map=".length()));
            } else if (arg.startsWith("--")) {
                usage();
            } else {
                positional.add(arg);
            }
        }
        if (positional.size() != 2 || !Set.of("f", "v", "vb").contains(format)
                || (segmentField == null) != segmentMappings.isEmpty()) {
            usage();
        }

        var copybook = Copybooks.parseAscii(Files.readString(Path.of(positional.get(0))));
        var data = Files.readAllBytes(Path.of(positional.get(1)));
        var filter = segmentField == null ? null : new SegmentFilter(copybook, segmentField, segmentMappings);

        var records = switch (format) {
            case "f" -> Records.fixed(data, copybook.getRecordSize());
            case "v" -> Records.rdw(data, rdwAdjustment);
            case "vb" -> Records.vb(data, rdwAdjustment);
            default -> throw new IllegalStateException(format);
        };

        for (var record : records) {
            System.out.println(Jsonifier.toJson(copybook, record, filter));
        }
    }

    private static void usage() {
        log.error("Usage: jsonify [--format=f|v|vb] [--rdw-adjustment=N] [--segment-field=NAME --segment-map=GROUP=VALUE ...] <copybook> <data>");
        System.exit(1);
    }
}
