package dgroomes;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RecordsTest {

    @Test
    void fixedLength() {
        var records = Records.fixed(ascii("ABCDEFG"), 3);

        assertEquals(2, records.size());
        assertArrayEquals(ascii("ABC"), records.get(0));
        assertArrayEquals(ascii("DEF"), records.get(1));
    }

    @Test
    void rdwGnuCobolStoresThePayloadLength() {
        var data = bytes(hex("00050000"), ascii("HELLO"), hex("00070000"), ascii("WORLDS!"));

        var records = Records.rdw(data, 0);

        assertEquals(2, records.size());
        assertArrayEquals(ascii("HELLO"), records.get(0));
        assertArrayEquals(ascii("WORLDS!"), records.get(1));
    }

    @Test
    void rdwIbmStoresPayloadPlusFour() {
        var data = bytes(hex("00090000"), ascii("HELLO"));

        var records = Records.rdw(data, -4);

        assertEquals(1, records.size());
        assertArrayEquals(ascii("HELLO"), records.get(0));
    }

    @Test
    void rdwRejectsLengthsThatOverrunTheFile() {
        var data = bytes(hex("00630000"), ascii("HELLO"));

        assertThrows(IllegalArgumentException.class, () -> Records.rdw(data, 0));
    }

    @Test
    void vbBlocksHoldRdwPrefixedRecords() {
        var block1 = bytes(hex("00020000"), ascii("AB"), hex("00030000"), ascii("CDE"));
        var block2 = bytes(hex("00020000"), ascii("FG"));
        var data = bytes(hex("000d0000"), block1, hex("00060000"), block2);

        var records = Records.vb(data, 0);

        assertEquals(List.of("AB", "CDE", "FG"), records.stream().map(r -> new String(r, StandardCharsets.US_ASCII)).toList());
    }

    static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    static byte[] hex(String text) {
        return HexFormat.of().parseHex(text);
    }

    static byte[] bytes(byte[]... parts) {
        var out = new ByteArrayOutputStream();
        for (var part : parts) {
            out.writeBytes(part);
        }
        return out.toByteArray();
    }
}
