package dgroomes;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) throws Exception {
        DeriveFormats.fromGnuCobolRdw(Path.of(".local/events-v.dat"));

        var spark = SparkSession.builder()
                .appName("cobrix-variable-block")
                .master("local[*]")
                .getOrCreate();

        var copybook = Path.of("event.cpy").toAbsolutePath().toUri().toString();
        var lenCopybook = Path.of("event-len.cpy").toAbsolutePath().toUri().toString();

        log.info("V (GnuCOBOL RDW, length is payload only)");
        queryV(spark, copybook, ".local/events-v.dat", 0).show(false);

        log.info("V (IBM RDW, length includes the 4-byte header, rdw_adjustment=-4)");
        queryV(spark, copybook, ".local/events-ibm.dat", -4).show(false);

        log.info("VB (first block is two records, second block is one)");
        queryVb(spark, copybook, ".local/events-vb.dat").show(false);

        log.info("F + record_length_field (REC_LEN is the full record, including its own 2 bytes)");
        queryLengthField(spark, lenCopybook, ".local/events-len.dat").show(false);

        spark.stop();
    }

    private static Dataset<Row> queryV(SparkSession spark, String copybook, String dataFile, int rdwAdjustment) {
        var reader = spark.read()
                .format("cobol")
                .option("copybook", copybook)
                .option("encoding", "ascii")
                .option("record_format", "V")
                .option("is_rdw_big_endian", "true")
                .option("generate_record_id", "true");
        if (rdwAdjustment != 0) {
            reader = reader.option("rdw_adjustment", Integer.toString(rdwAdjustment));
        }
        var events = reader.load(Path.of(dataFile).toAbsolutePath().toString());
        events.createOrReplaceTempView("events");
        return spark.sql("SELECT Record_Byte_Length, REC_TYPE, NOTE, AMOUNT FROM events");
    }

    private static Dataset<Row> queryVb(SparkSession spark, String copybook, String dataFile) {
        var events = spark.read()
                .format("cobol")
                .option("copybook", copybook)
                .option("encoding", "ascii")
                .option("record_format", "VB")
                .option("is_rdw_big_endian", "true")
                .option("is_bdw_big_endian", "true")
                .option("generate_record_id", "true")
                .load(Path.of(dataFile).toAbsolutePath().toString());
        events.createOrReplaceTempView("events");
        return spark.sql("SELECT Record_Byte_Length, REC_TYPE, NOTE, AMOUNT FROM events");
    }

    private static Dataset<Row> queryLengthField(SparkSession spark, String copybook, String dataFile) {
        var events = spark.read()
                .format("cobol")
                .option("copybook", copybook)
                .option("encoding", "ascii")
                .option("record_format", "F")
                .option("record_length_field", "REC_LEN")
                .load(Path.of(dataFile).toAbsolutePath().toString());
        events.createOrReplaceTempView("events");
        return spark.sql("SELECT REC_LEN, REC_TYPE, NOTE, AMOUNT FROM events");
    }
}
