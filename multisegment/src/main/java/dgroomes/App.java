package dgroomes;

import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) throws Exception {
        var spark = SparkSession.builder()
                .appName("cobrix-multisegment")
                .master("local[*]")
                .getOrCreate();

        var copybook = Path.of("company.cpy").toAbsolutePath().toUri().toString();
        var data = Path.of(".local/companies.dat").toAbsolutePath().toString();

        var parties = spark.read()
                .format("cobol")
                .option("copybook", copybook)
                .option("encoding", "ascii")
                .option("record_format", "V")
                .option("is_rdw_big_endian", "true")
                .option("segment_field", "SEGMENT_ID")
                .option("segment_id_level0", "C")
                .option("segment_id_level1", "P")
                .option("segment_id_prefix", "ID")
                .option("redefine_segment_id_map:0", "COMPANY => C")
                .option("redefine_segment_id_map:1", "CONTACT => P")
                .load(data);

        parties.createOrReplaceTempView("parties");
        log.info("segments");
        spark.sql("SELECT * FROM parties").show(false);

        spark.sql("""
                SELECT Seg_Id0, COMPANY_ID, COMPANY.COMPANY_NAME, COMPANY.BALANCE
                FROM parties
                WHERE SEGMENT_ID = 'C'
                """).createOrReplaceTempView("companies");

        spark.sql("""
                SELECT Seg_Id0, CONTACT.PERSON_NAME, CONTACT.PHONE
                FROM parties
                WHERE SEGMENT_ID = 'P'
                """).createOrReplaceTempView("contacts");

        log.info("companies joined to contacts on Seg_Id0");
        spark.sql("""
                SELECT
                  companies.COMPANY_ID,
                  companies.COMPANY_NAME,
                  companies.BALANCE,
                  contacts.PERSON_NAME,
                  contacts.PHONE
                FROM companies
                JOIN contacts ON companies.Seg_Id0 = contacts.Seg_Id0
                ORDER BY companies.COMPANY_ID, contacts.PERSON_NAME
                """).show(false);

        spark.stop();
    }
}
