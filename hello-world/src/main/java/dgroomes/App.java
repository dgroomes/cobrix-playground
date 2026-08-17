package dgroomes;

import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import za.co.absa.cobrix.cobol.parser.CopybookParser;
import za.co.absa.cobrix.cobol.parser.policies.CommentPolicy;

import java.nio.file.Files;
import java.nio.file.Path;

public class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) throws Exception {
        var copybookText = Files.readString(Path.of("customer.cpy"));
        log.info("{}", CopybookParser.parseSimple(copybookText, false, true, new CommentPolicy(true, 6, 72), false, false).generateRecordLayoutPositions());

        var spark = SparkSession.builder()
                .appName("cobrix-hello-world")
                .master("local[*]")
                .getOrCreate();

        var copybook = Path.of("customer.cpy").toAbsolutePath().toUri().toString();
        var data = Path.of(".local/customers.dat").toAbsolutePath().toString();

        var customers = spark.read()
                .format("cobol")
                .option("copybook", copybook)
                .option("encoding", "ascii")
                .option("record_format", "F")
                .load(data);

        customers.createOrReplaceTempView("customers");
        customers.printSchema();
        spark.sql("SELECT CUST_ID, CUST_COUNT, CUST_NAME, CUST_BALANCE FROM customers").show(false);

        spark.stop();
    }
}
