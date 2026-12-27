package com.jk.explore.infra.dynamodb;

import java.net.URI;
import java.util.List;
import java.util.Map;
import org.testcontainers.containers.GenericContainer;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.TransactWriteItem;
import software.amazon.awssdk.services.dynamodb.model.TransactionCanceledException;
import software.amazon.awssdk.services.dynamodb.model.Update;

/** A small online game and its players. */
public final class GameScores {

    static final String IMAGE = "amazon/dynamodb-local:3.3.2";
    private static final String TABLE = "game";

    private GameScores() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 320, 8000)) {
            server.start();
            try (DynamoDbClient db = connect(server)) {
                createTable(db);
                play(story, db);
            }
        }
        return story.text();
    }

    private static void play(Story story, DynamoDbClient db) {
        story.moment("A PLAYER SIGNS UP");
        put(db, Map.of("player", text("kai"), "what", text("profile"), "coins", number(100), "swords", number(0)));
        put(db, Map.of("player", text("mina"), "what", text("profile"), "coins", number(20), "swords", number(1)));
        story.say("kai starts with " + profile(db, "kai").get("coins").n() + " coins");

        story.moment("ALL MATCHES OF ONE PLAYER");
        match(db, "kai", 2, 340);
        match(db, "kai", 1, 120);
        match(db, "kai", 3, 510);
        match(db, "mina", 1, 480);
        var matches = db.query(q -> q.tableName(TABLE)
                .keyConditionExpression("player = :p AND begins_with(what, :m)")
                .expressionAttributeValues(Map.of(":p", text("kai"), ":m", text("match#")))).items();
        matches.forEach(m -> story.say(m.get("what").s() + ": " + m.get("score").n() + " points"));

        story.moment("SPENDING COINS");
        story.say("kai buys a shield for 70: " + spend(db, "kai", 70));
        story.say("kai buys a helmet for 70: " + spend(db, "kai", 70));
        story.say("coins left: " + profile(db, "kai").get("coins").n());

        story.moment("THE BEST SCORES");
        db.query(q -> q.tableName(TABLE).indexName("best-scores")
                        .keyConditionExpression("game_mode = :g").expressionAttributeValues(Map.of(":g", text("ranked")))
                        .scanIndexForward(false).limit(3)).items()
                .forEach(m -> story.say(m.get("score").n() + "  " + m.get("player").s()));

        story.moment("LOOKING EVERYWHERE");
        for (int i = 1; i <= 200; i++) {
            put(db, Map.of("player", text("guest" + i), "what", text("profile"), "coins", number(0), "swords", number(0)));
        }
        var query = db.query(q -> q.tableName(TABLE).keyConditionExpression("player = :p")
                .expressionAttributeValues(Map.of(":p", text("kai"))));
        var scan = db.scan(s -> s.tableName(TABLE).filterExpression("player = :p")
                .expressionAttributeValues(Map.of(":p", text("kai"))));
        story.say("query: found " + query.count() + ", items read: " + query.scannedCount());
        story.say("scan:  found " + scan.count() + ", items read: " + scan.scannedCount());

        story.moment("TRADING A SWORD");
        story.say("mina sells her sword to kai for 30: " + trade(db, "mina", "kai", 30));
        story.say("kai: " + bag(db, "kai") + ", mina: " + bag(db, "mina"));
        story.say("mina sells another one for 30: " + trade(db, "mina", "kai", 30));
        story.say("kai: " + bag(db, "kai") + ", mina: " + bag(db, "mina"));
    }

    /** Takes the coins only if there are enough, in one step inside the database. */
    private static String spend(DynamoDbClient db, String player, int price) {
        try {
            db.updateItem(u -> u.tableName(TABLE).key(key(player)).updateExpression("SET coins = coins - :c")
                    .conditionExpression("coins >= :c").expressionAttributeValues(Map.of(":c", number(price))));
            return "BOUGHT";
        } catch (ConditionalCheckFailedException e) {
            return "REFUSED, not enough coins";
        }
    }

    private static String trade(DynamoDbClient db, String seller, String buyer, int price) {
        Map<String, AttributeValue> values = Map.of(":c", number(price), ":one", number(1));
        Update sells = Update.builder().tableName(TABLE).key(key(seller)).conditionExpression("swords >= :one")
                .updateExpression("SET swords = swords - :one, coins = coins + :c").expressionAttributeValues(values).build();
        Update buys = Update.builder().tableName(TABLE).key(key(buyer)).conditionExpression("coins >= :c")
                .updateExpression("SET swords = swords + :one, coins = coins - :c").expressionAttributeValues(values).build();
        try {
            db.transactWriteItems(t -> t.transactItems(
                    TransactWriteItem.builder().update(sells).build(), TransactWriteItem.builder().update(buys).build()));
            return "DONE";
        } catch (TransactionCanceledException e) {
            return "REFUSED, nothing changed for either of them";
        }
    }

    private static String bag(DynamoDbClient db, String player) {
        var profile = profile(db, player);
        return profile.get("coins").n() + " coins and " + profile.get("swords").n() + " swords";
    }

    private static void match(DynamoDbClient db, String player, int number, int score) {
        put(db, Map.of("player", text(player), "what", text("match#" + number), "score", number(score), "game_mode", text("ranked")));
    }

    private static Map<String, AttributeValue> profile(DynamoDbClient db, String player) {
        return db.getItem(g -> g.tableName(TABLE).key(key(player)).consistentRead(true)).item();
    }

    private static Map<String, AttributeValue> key(String player) {
        return Map.of("player", text(player), "what", text("profile"));
    }

    private static void put(DynamoDbClient db, Map<String, AttributeValue> item) {
        db.putItem(p -> p.tableName(TABLE).item(item));
    }

    private static AttributeValue text(String value) {
        return AttributeValue.fromS(value);
    }

    private static AttributeValue number(int value) {
        return AttributeValue.fromN(Integer.toString(value));
    }

    private static void createTable(DynamoDbClient db) {
        db.createTable(t -> t.tableName(TABLE).billingMode(BillingMode.PAY_PER_REQUEST)
                .attributeDefinitions(attribute("player", ScalarAttributeType.S), attribute("what", ScalarAttributeType.S),
                        attribute("game_mode", ScalarAttributeType.S), attribute("score", ScalarAttributeType.N))
                .keySchema(part("player", KeyType.HASH), part("what", KeyType.RANGE))
                .globalSecondaryIndexes(i -> i.indexName("best-scores")
                        .keySchema(part("game_mode", KeyType.HASH), part("score", KeyType.RANGE))
                        .projection(p -> p.projectionType(ProjectionType.ALL))));
        db.waiter().waitUntilTableExists(d -> d.tableName(TABLE));
    }

    private static AttributeDefinition attribute(String name, ScalarAttributeType type) {
        return AttributeDefinition.builder().attributeName(name).attributeType(type).build();
    }

    private static KeySchemaElement part(String name, KeyType type) {
        return KeySchemaElement.builder().attributeName(name).keyType(type).build();
    }

    /** The local server accepts any name and password; these are made up. */
    private static DynamoDbClient connect(GenericContainer<?> server) {
        return DynamoDbClient.builder()
                .endpointOverride(URI.create("http://127.0.0.1:" + server.getMappedPort(8000)))
                .region(Region.EU_WEST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")))
                .httpClient(UrlConnectionHttpClient.create())
                .build();
    }
}
