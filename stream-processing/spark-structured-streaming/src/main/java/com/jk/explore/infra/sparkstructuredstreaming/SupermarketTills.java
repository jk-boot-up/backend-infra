package com.jk.explore.infra.sparkstructuredstreaming;

import static org.apache.spark.sql.functions.col;
import static org.apache.spark.sql.functions.date_format;
import static org.apache.spark.sql.functions.sum;
import static org.apache.spark.sql.functions.window;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.apache.spark.api.java.function.VoidFunction2;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.streaming.StreamingQuery;
import org.apache.spark.sql.streaming.Trigger;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;

/** A supermarket whose tills drop their receipts into a folder. */
public final class SupermarketTills {

    private static final StructType RECEIPT = new StructType()
            .add("product", DataTypes.IntegerType).add("amount", DataTypes.IntegerType).add("at", DataTypes.TimestampType);

    private final SparkSession spark;
    private final Path folder;
    private final Story story = new Story();
    private int files;
    private long rowsRead;

    private SupermarketTills(SparkSession spark, Path folder) {
        this.spark = spark;
        this.folder = folder;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Path folder = Files.createTempDirectory("tills");
        SparkSession spark = SparkSession.builder().appName("tills").master("local[2]")
                .config("spark.ui.enabled", "false").config("spark.driver.host", "127.0.0.1").config("spark.driver.bindAddress", "127.0.0.1")
                .config("spark.sql.shuffle.partitions", "2").config("spark.sql.session.timeZone", "UTC")
                .config("spark.sql.warehouse.dir", folder.resolve("warehouse").toString()).getOrCreate();
        try {
            SupermarketTills shop = new SupermarketTills(spark, folder);
            shop.play();
            return shop.story.text();
        } finally {
            spark.stop();
            deleteAll(folder);
        }
    }

    private void play() throws Exception {
        Files.createDirectories(folder.resolve("receipts"));
        Map<String, Long> takings = new TreeMap<>();

        story.moment("THE FIRST FILES ARRIVE");
        receipt("1,30,09:05", "2,10,09:10");
        receipt("1,20,09:40");
        Dataset<Row> perProduct = receipts().groupBy("product").agg(sum("amount").as("total"));
        read(perProduct, "per-product", takings);
        story.say("two tills send 3 receipts, rows read: " + rowsRead);
        takings.forEach((product, total) -> story.say("product " + product + ": " + total));

        story.moment("ONLY THE NEW FILE");
        receipt("2,5,10:15", "3,50,10:20");
        read(perProduct, "per-product", takings);
        story.say("one more file, rows read this time: " + rowsRead);
        takings.forEach((product, total) -> story.say("product " + product + ": " + total));

        story.moment("NAMES INSTEAD OF NUMBERS");
        Dataset<Row> names = spark.createDataFrame(List.of(RowFactory.create(1, "bread"), RowFactory.create(2, "milk"), RowFactory.create(3, "cheese")),
                new StructType().add("product", DataTypes.IntegerType).add("name", DataTypes.StringType));
        Map<String, Long> named = new TreeMap<>();
        read(receipts().join(names, "product").groupBy("name").agg(sum("amount").as("total")), "named", named);
        story.say(named.toString());

        story.moment("THE TILL THAT WAS OFFLINE");
        Map<String, Long> hourly = new TreeMap<>();
        Dataset<Row> perHour = receipts().withWatermark("at", "30 minutes").groupBy(window(col("at"), "1 hour"))
                .agg(sum("amount").as("total")).select(date_format(col("window.start"), "HH:mm").as("hour"), col("total"));
        read(perHour, "hourly", hourly);
        story.say("takings by hour: " + hourly);
        receipt("1,100,12:00");
        read(perHour, "hourly", hourly);
        receipt("1,7,11:45", "1,999,09:30");
        read(perHour, "hourly", hourly);
        story.say("it is 12:00, then two old receipts turn up: 7 from 11:45, and 999 from 9:30");
        story.say("up to half an hour late still counts: 11:00 has " + hourly.get("11:00"));
        story.say("9:30 is too late, 9:00 stays at " + hourly.get("09:00"));
    }

    private Dataset<Row> receipts() {
        return spark.readStream().schema(RECEIPT).json(folder.resolve("receipts").toString());
    }

    /** Handles everything that is new, remembers its place in a checkpoint folder, and stops. */
    private void read(Dataset<Row> question, String name, Map<String, Long> answers) throws Exception {
        StreamingQuery query = question.writeStream().outputMode("update").trigger(Trigger.AvailableNow())
                .option("checkpointLocation", folder.resolve("checkpoint-" + name).toString())
                .foreachBatch((VoidFunction2<Dataset<Row>, Long>) (rows, batch) ->
                        rows.collectAsList().forEach(r -> answers.put(String.valueOf(r.get(0)), r.getLong(1))))
                .start();
        query.awaitTermination();
        rowsRead = 0;
        for (var progress : query.recentProgress()) {
            rowsRead += progress.numInputRows();
        }
    }

    /** Writes the file somewhere else first and then moves it, so Spark never sees half a file. */
    private void receipt(String... lines) throws IOException {
        StringBuilder json = new StringBuilder();
        for (String line : lines) {
            String[] part = line.split(",");
            json.append("{\"product\":%s,\"amount\":%s,\"at\":\"2030-05-06T%s:00Z\"}%n".formatted(part[0], part[1], part[2]));
        }
        Path draft = folder.resolve("draft.json");
        Files.writeString(draft, json);
        Files.move(draft, folder.resolve("receipts").resolve("file-" + ++files + ".json"), StandardCopyOption.ATOMIC_MOVE);
    }

    private static void deleteAll(Path folder) throws IOException {
        List<Path> paths;
        try (var walk = Files.walk(folder)) {
            paths = walk.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : paths) {
            Files.deleteIfExists(path);
        }
    }
}
