package dgroomes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Splits a flat file's bytes into records. Descriptor words are 4 bytes: a big-endian 16-bit length and two zero
 * bytes. GnuCOBOL stores the payload length. An IBM RDW stores payload + 4, which is what --rdw-adjustment=-4 is for.
 */
final class Records {

    static List<byte[]> fixed(byte[] data, int recordSize) {
        var records = new ArrayList<byte[]>();
        for (var offset = 0; offset + recordSize <= data.length; offset += recordSize) {
            records.add(Arrays.copyOfRange(data, offset, offset + recordSize));
        }
        return records;
    }

    static List<byte[]> rdw(byte[] data, int rdwAdjustment) {
        var records = new ArrayList<byte[]>();
        var offset = 0;
        while (offset + 4 <= data.length) {
            var length = readLength(data, offset) + rdwAdjustment;
            offset += 4;
            if (length < 0 || offset + length > data.length) {
                throw new IllegalArgumentException("Record length %d at offset %d does not fit the file. Wrong format or --rdw-adjustment?".formatted(length, offset - 4));
            }
            records.add(Arrays.copyOfRange(data, offset, offset + length));
            offset += length;
        }
        return records;
    }

    /**
     * VB is blocked: a BDW describes a block, and the block contains RDW-prefixed records. Like Cobrix's defaults,
     * the stored BDW length excludes the BDW's own 4 bytes.
     */
    static List<byte[]> vb(byte[] data, int rdwAdjustment) {
        var records = new ArrayList<byte[]>();
        var offset = 0;
        while (offset + 4 <= data.length) {
            var blockLength = readLength(data, offset);
            offset += 4;
            if (offset + blockLength > data.length) {
                throw new IllegalArgumentException("Block length %d at offset %d does not fit the file.".formatted(blockLength, offset - 4));
            }
            records.addAll(rdw(Arrays.copyOfRange(data, offset, offset + blockLength), rdwAdjustment));
            offset += blockLength;
        }
        return records;
    }

    private static int readLength(byte[] data, int offset) {
        return ((data[offset] & 0xff) << 8) | (data[offset + 1] & 0xff);
    }
}
