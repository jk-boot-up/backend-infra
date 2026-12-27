package com.jk.explore.infra.mongodb;

import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.ValidationOptions;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.bson.Document;
import org.testcontainers.containers.GenericContainer;

/** A museum and the list of everything it owns. */
public final class Museum {

    static final String IMAGE = "mongo:9.0.9";

    private Museum() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 400, 27017)
                .withCommand("--replSet", "museum", "--bind_ip_all", "--wiredTigerCacheSizeGB", "0.25")) {
            server.start();
            try (MongoClient client = connect(server)) {
                MongoDatabase db = client.getDatabase("museum");
                MongoCollection<Document> objects = db.getCollection("objects");
                catalogue(story, objects);
                bigCatalogue(story, db);
                rule(story, db);
                lending(story, client, db);
                guard(story, db);
            }
        }
        return story.text();
    }

    private static void catalogue(Story story, MongoCollection<Document> objects) {
        story.moment("EVERYTHING IN ONE COLLECTION");
        objects.insertMany(List.of(
                Document.parse("{name: 'Blue Harbour', kind: 'painting', hall: 1, painter: 'Ida Holm', size: {width: 80, height: 60}}"),
                Document.parse("{name: 'Rex', kind: 'dinosaur', hall: 2, bones: 180, found: ['Canada', 'Alberta']}"),
                Document.parse("{name: 'Old Penny', kind: 'coin', hall: 1, grams: 9, metals: ['copper', 'tin']}")));
        for (Document object : objects.find().sort(Sorts.ascending("name"))) {
            object.remove("_id");
            story.say(object.getString("name") + ": " + String.join(", ", object.keySet()));
        }

        story.moment("FINDING THINGS");
        story.say("wider than 70: " + names(objects, Filters.gt("size.width", 70)));
        story.say("made with tin: " + names(objects, Filters.eq("metals", "tin")));

        story.moment("A VISITOR LEAVES A COMMENT");
        objects.updateOne(Filters.eq("name", "Rex"), Updates.push("comments", new Document("by", "Leo, 6").append("text", "He is big!")));
        objects.updateOne(Filters.eq("name", "Rex"), Updates.push("comments", new Document("by", "Ann").append("text", "Loved it")));
        Document rex = objects.find(Filters.eq("name", "Rex")).first();
        rex.getList("comments", Document.class).forEach(c -> story.say(c.getString("by") + ": " + c.getString("text")));
    }

    private static List<String> names(MongoCollection<Document> objects, org.bson.conversions.Bson filter) {
        return objects.find(filter).projection(Projections.include("name")).map(d -> d.getString("name")).into(new ArrayList<>());
    }

    private static void bigCatalogue(Story story, MongoDatabase db) {
        story.moment("THE CATALOGUE GROWS");
        MongoCollection<Document> all = db.getCollection("archive");
        all.insertMany(IntStream.rangeClosed(1, 20_000)
                .mapToObj(i -> new Document("number", i).append("hall", 1 + i % 4).append("grams", i % 100)).toList());
        story.say("20000 objects, looking for number 4711");
        story.say("without an index, documents looked at: " + looked(all));
        all.createIndex(Indexes.ascending("number"));
        story.say("with an index, documents looked at: " + looked(all));

        story.moment("HOW MUCH IS IN EACH HALL");
        for (Document hall : all.aggregate(List.of(
                Aggregates.match(Filters.gte("grams", 50)),
                Aggregates.group("$hall", Accumulators.sum("objects", 1), Accumulators.avg("grams", "$grams")),
                Aggregates.sort(Sorts.ascending("_id"))))) {
            story.say("hall " + hall.get("_id") + ": " + hall.get("objects") + " heavy objects, " + hall.get("grams") + " grams on average");
        }
    }

    private static int looked(MongoCollection<Document> all) {
        return all.find(Filters.eq("number", 4711)).explain(com.mongodb.ExplainVerbosity.EXECUTION_STATS)
                .get("executionStats", Document.class).getInteger("totalDocsExamined");
    }

    private static void rule(Story story, MongoDatabase db) {
        story.moment("A RULE FOR NEW OBJECTS");
        db.createCollection("gifts", new CreateCollectionOptions().validationOptions(new ValidationOptions()
                .validator(Filters.jsonSchema(Document.parse("{required: ['name'], properties: {name: {bsonType: 'string'}}}")))));
        MongoCollection<Document> gifts = db.getCollection("gifts");
        gifts.insertOne(new Document("name", "Silver Spoon"));
        story.say("a gift with a name: accepted");
        try {
            gifts.insertOne(new Document("grams", 40));
        } catch (MongoWriteException e) {
            story.say("a gift without a name: REFUSED");
        }
    }

    private static void lending(Story story, MongoClient client, MongoDatabase db) {
        story.moment("LENDING A PAINTING");
        MongoCollection<Document> objects = db.getCollection("objects");
        MongoCollection<Document> loans = db.getCollection("loans");
        var painting = Filters.eq("name", "Blue Harbour");
        try (var session = client.startSession()) {
            session.startTransaction();
            objects.updateOne(session, painting, Updates.set("away", true));
            loans.insertOne(session, new Document("object", "Blue Harbour").append("to", "Paris"));
            session.abortTransaction();
            story.say("Paris changes its mind: away = " + objects.find(painting).first().getBoolean("away", false)
                    + ", loans = " + loans.countDocuments());
            session.withTransaction(() -> {
                objects.updateOne(session, painting, Updates.set("away", true));
                return loans.insertOne(session, new Document("object", "Blue Harbour").append("to", "Madrid"));
            });
            story.say("Madrid signs: away = " + objects.find(painting).first().getBoolean("away", false)
                    + ", loans = " + loans.countDocuments());
        }
    }

    private static void guard(Story story, MongoDatabase db) {
        story.moment("THE GUARD IS TOLD");
        MongoCollection<Document> doors = db.getCollection("doors");
        try (var changes = doors.watch().cursor()) {
            doors.insertOne(new Document("door", "north").append("open", false));
            doors.updateOne(Filters.eq("door", "north"), Updates.set("open", true));
            story.say("first message: a door was added, " + changes.next().getFullDocument().getString("door"));
            story.say("second message: the change was " + changes.next().getUpdateDescription().getUpdatedFields().toJson());
        }
    }

    private static MongoClient connect(GenericContainer<?> server) throws InterruptedException {
        MongoClient client = MongoClients.create("mongodb://127.0.0.1:" + server.getMappedPort(27017) + "/?directConnection=true");
        client.getDatabase("admin").runCommand(Document.parse(
                "{replSetInitiate: {_id: 'museum', members: [{_id: 0, host: 'localhost:27017'}]}}"));
        for (int attempt = 0; attempt < 120; attempt++) {
            if (client.getDatabase("admin").runCommand(new Document("hello", 1)).getBoolean("isWritablePrimary", false)) {
                return client;
            }
            Thread.sleep(250);
        }
        throw new IllegalStateException("The server did not become the main one");
    }
}
