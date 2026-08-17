package dgroomes;

import org.junit.jupiter.api.Test;

import java.util.List;

import static dgroomes.RecordsTest.ascii;
import static dgroomes.RecordsTest.bytes;
import static dgroomes.RecordsTest.hex;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonifierTest {

    private static final String CUSTOMER_COPYBOOK = """
                   01  CUSTOMER-RECORD.
                       05  CUST-ID         PIC 9(5).
                       05  CUST-COUNT      PIC 9(4) COMP.
                       05  CUST-NAME       PIC X(20).
                       05  CUST-BALANCE    PIC S9(5)V99 COMP-3.
            """;

    private static final String PARTY_COPYBOOK = """
                   01  PARTY-RECORD.
                       05  SEGMENT-ID          PIC X.
                       05  COMPANY-ID          PIC 9(5).
                       05  CONTACT.
                           10  PERSON-NAME     PIC X(15).
                           10  PHONE           PIC X(12).
                       05  COMPANY REDEFINES CONTACT.
                           10  COMPANY-NAME    PIC X(15).
                           10  BALANCE         PIC S9(7)V99 COMP-3.
            """;

    @Test
    void binaryAndPackedDecimalFields() {
        var copybook = Copybooks.parseAscii(CUSTOMER_COPYBOOK);
        var record = bytes(ascii("10001"), hex("0003"), ascii("ADA LOVELACE        "), hex("0125050c"));

        var json = Jsonifier.toJson(copybook, record);

        assertEquals("{\"CUST_ID\":10001,\"CUST_COUNT\":3,\"CUST_NAME\":\"ADA LOVELACE\",\"CUST_BALANCE\":1250.50}", json);
    }

    @Test
    void negativePackedDecimal() {
        var copybook = Copybooks.parseAscii(CUSTOMER_COPYBOOK);
        var record = bytes(ascii("10001"), hex("0003"), ascii("ADA LOVELACE        "), hex("0125050d"));

        var json = Jsonifier.toJson(copybook, record);

        assertEquals("{\"CUST_ID\":10001,\"CUST_COUNT\":3,\"CUST_NAME\":\"ADA LOVELACE\",\"CUST_BALANCE\":-1250.50}", json);
    }

    @Test
    void redefinesViewsAppearSideBySide() {
        var copybook = Copybooks.parseAscii(PARTY_COPYBOOK);
        // A company record is 26 bytes: the COMPANY view fits, but the CONTACT view's PHONE runs past the end.
        var record = bytes(ascii("C"), ascii("10001"), ascii("ACME CORP      "), hex("000999900c"));

        var json = Jsonifier.toJson(copybook, record);

        assertEquals("{\"SEGMENT_ID\":\"C\",\"COMPANY_ID\":10001,"
                + "\"CONTACT\":{\"PERSON_NAME\":\"ACME CORP\",\"PHONE\":null},"
                + "\"COMPANY\":{\"COMPANY_NAME\":\"ACME CORP\",\"BALANCE\":9999.00}}", json);
    }

    @Test
    void invalidPackedDecimalDecodesToNull() {
        var copybook = Copybooks.parseAscii(PARTY_COPYBOOK);
        // A contact record is 33 bytes. The COMPANY view's BALANCE lands on phone text, which is not packed decimal.
        var record = bytes(ascii("P"), ascii("10001"), ascii("ADA LOVELACE   "), ascii("555-0101    "));

        var json = Jsonifier.toJson(copybook, record);

        assertEquals("{\"SEGMENT_ID\":\"P\",\"COMPANY_ID\":10001,"
                + "\"CONTACT\":{\"PERSON_NAME\":\"ADA LOVELACE\",\"PHONE\":\"555-0101\"},"
                + "\"COMPANY\":{\"COMPANY_NAME\":\"ADA LOVELACE\",\"BALANCE\":null}}", json);
    }

    @Test
    void segmentFilterKeepsOnlyTheMatchingView() {
        var copybook = Copybooks.parseAscii(PARTY_COPYBOOK);
        // Field and group names are normalized, so hyphens and lowercase work too.
        var filter = new SegmentFilter(copybook, "segment-id", List.of("company=C", "contact=P"));
        var companyRecord = bytes(ascii("C"), ascii("10001"), ascii("ACME CORP      "), hex("000999900c"));
        var contactRecord = bytes(ascii("P"), ascii("10001"), ascii("ADA LOVELACE   "), ascii("555-0101    "));

        assertEquals("{\"SEGMENT_ID\":\"C\",\"COMPANY_ID\":10001,"
                + "\"COMPANY\":{\"COMPANY_NAME\":\"ACME CORP\",\"BALANCE\":9999.00}}",
                Jsonifier.toJson(copybook, companyRecord, filter));
        assertEquals("{\"SEGMENT_ID\":\"P\",\"COMPANY_ID\":10001,"
                + "\"CONTACT\":{\"PERSON_NAME\":\"ADA LOVELACE\",\"PHONE\":\"555-0101\"}}",
                Jsonifier.toJson(copybook, contactRecord, filter));
    }

    @Test
    void segmentFilterOmitsAllMappedViewsWhenNothingMatches() {
        var copybook = Copybooks.parseAscii(PARTY_COPYBOOK);
        var filter = new SegmentFilter(copybook, "SEGMENT-ID", List.of("COMPANY=C", "CONTACT=P"));
        var record = bytes(ascii("X"), ascii("10001"), ascii("ACME CORP      "), hex("000999900c"));

        assertEquals("{\"SEGMENT_ID\":\"X\",\"COMPANY_ID\":10001}", Jsonifier.toJson(copybook, record, filter));
    }

    @Test
    void escapesQuotesAndBackslashes() {
        var copybook = Copybooks.parseAscii("""
                       01  REC.
                           05  TXT     PIC X(6).
                """);
        var record = ascii("A\"B\\C ");

        var json = Jsonifier.toJson(copybook, record);

        assertEquals("{\"TXT\":\"A\\\"B\\\\C\"}", json);
    }
}
