package dgroomes;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class DeriveFormats {

    static void fromGnuCobolRdw(Path vFile) throws Exception {
        var records = readGnuRdw(vFile);
        writeIbmRdw(Path.of(".local/events-ibm.dat"), records);
        writeVb(Path.of(".local/events-vb.dat"), records);
        writeLengthPrefixed(Path.of(".local/events-len.dat"), records);
    }

    private static List<byte[]> readGnuRdw(Path file) throws Exception {
        var bytes = Files.readAllBytes(file);
        var records = new ArrayList<byte[]>();
        var i = 0;
        while (i + 4 <= bytes.length) {
            var len = ((bytes[i] & 0xff) << 8) | (bytes[i + 1] & 0xff);
            i += 4;
            var rec = new byte[len];
            System.arraycopy(bytes, i, rec, 0, len);
            records.add(rec);
            i += len;
        }
        return records;
    }

    private static void writeIbmRdw(Path out, List<byte[]> records) throws Exception {
        var buf = new ByteArrayOutputStream();
        for (var rec : records) {
            writeDescriptorWord(buf, rec.length + 4);
            buf.write(rec);
        }
        Files.write(out, buf.toByteArray());
    }

    private static void writeVb(Path out, List<byte[]> records) throws Exception {
        var buf = new ByteArrayOutputStream();
        writeBlock(buf, records.subList(0, Math.min(2, records.size())));
        if (records.size() > 2) {
            writeBlock(buf, records.subList(2, records.size()));
        }
        Files.write(out, buf.toByteArray());
    }

    private static void writeBlock(ByteArrayOutputStream buf, List<byte[]> records) {
        var block = 0;
        for (var rec : records) {
            block += 4 + rec.length;
        }
        writeDescriptorWord(buf, block);
        for (var rec : records) {
            writeDescriptorWord(buf, rec.length);
            buf.write(rec, 0, rec.length);
        }
    }

    private static void writeLengthPrefixed(Path out, List<byte[]> records) throws Exception {
        var buf = new ByteArrayOutputStream();
        for (var rec : records) {
            var total = 2 + rec.length;
            buf.write((total >> 8) & 0xff);
            buf.write(total & 0xff);
            buf.write(rec);
        }
        Files.write(out, buf.toByteArray());
    }

    private static void writeDescriptorWord(ByteArrayOutputStream buf, int length) {
        buf.write((length >> 8) & 0xff);
        buf.write(length & 0xff);
        buf.write(0);
        buf.write(0);
    }
}
