package com.jk.explore.infra.weaviate;

import io.weaviate.client6.v1.api.WeaviateClient;
import io.weaviate.client6.v1.api.collections.CollectionHandle;
import io.weaviate.client6.v1.api.collections.Property;
import io.weaviate.client6.v1.api.collections.VectorConfig;
import io.weaviate.client6.v1.api.collections.Vectors;
import io.weaviate.client6.v1.api.collections.query.Filter;
import io.weaviate.client6.v1.api.collections.query.NearVector;
import io.weaviate.client6.v1.api.collections.query.QueryResponse;
import io.weaviate.client6.v1.api.collections.tenants.Tenant;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.testcontainers.containers.wait.strategy.Wait;

/** The help page of a phone company. */
public final class HelpCentre {

    static final String IMAGE = "semitechnologies/weaviate:1.38.26";

    private HelpCentre() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 256, 8080, 50051)
                // Weaviate stops accepting data when the disk is 90 percent full. For this small story that does not matter.
                .withEnv("DISK_USE_READONLY_PERCENTAGE", "0")
                .withEnv("AUTHENTICATION_ANONYMOUS_ACCESS_ENABLED", "true").withEnv("PERSISTENCE_DATA_PATH", "/var/lib/weaviate")
                .withEnv("DISABLE_TELEMETRY", "true").withEnv("CLUSTER_HOSTNAME", "node1").withEnv("DEFAULT_VECTORIZER_MODULE", "none")
                .withEnv("CLUSTER_ADVERTISE_ADDR", "127.0.0.1")
                .waitingFor(Wait.forHttp("/v1/.well-known/ready").forPort(8080))) {
            server.start();
            try (WeaviateClient db = WeaviateClient.connectToLocal(c -> c.host("127.0.0.1")
                    .port(server.getMappedPort(8080)).grpcPort(server.getMappedPort(50051)))) {
                help(story, db);
                twoCompanies(story, db);
            }
        }
        return story.text();
    }

    private static void help(Story story, WeaviateClient db) throws IOException {
        story.moment("ARTICLES WITH A MEANING");
        CollectionHandle<Map<String, Object>> articles = db.collections.create("Article", c -> c
                .properties(Property.text("title"), Property.text("body"), Property.integer("since"))
                .vectorConfig(VectorConfig.selfProvided()));
        add(articles, "Phone does not start", "Hold the button for ten seconds", 2020, 9, 1, 0);
        add(articles, "Battery empties fast", "Lower the brightness", 2024, 8, 2, 0);
        add(articles, "No signal", "Code E42 means the card is not found", 2020, 1, 9, 0);
        add(articles, "Understanding your bill", "The first month costs more", 2020, 0, 1, 9);
        story.say("4 articles, each with a meaning: power, network, billing");

        story.moment("\"MY SCREEN IS BLACK\"");
        float[] blackScreen = {9, 0, 0};
        story.say("by exact words: " + titles(articles.query.bm25("my screen is black", q -> q.limit(1))));
        story.say("by meaning: " + titles(articles.query.nearVector(blackScreen, q -> q.limit(1))));

        story.moment("\"E42\"");
        story.say("by exact words: " + titles(articles.query.bm25("E42", q -> q.limit(1))));

        story.moment("BOTH TOGETHER");
        story.say("a customer writes: my phone is dead, it says E42");
        story.say("the dial on words:   " + titles(articles.query.hybrid("E42", q -> q.nearVector(NearVector.of(blackScreen)).alpha(0f).limit(1))));
        story.say("the dial on meaning: " + titles(articles.query.hybrid("E42", q -> q.nearVector(NearVector.of(blackScreen)).alpha(1f).limit(1))));

        story.moment("ONLY FOR NEW PHONES");
        story.say("about power, for phones since 2024: " + titles(articles.query.nearVector(blackScreen,
                q -> q.limit(1).filters(Filter.property("since").gte(2024)))));
    }

    private static void twoCompanies(Story story, WeaviateClient db) throws IOException {
        story.moment("TWO COMPANIES, ONE SERVER");
        CollectionHandle<Map<String, Object>> shared = db.collections.create("Note", c -> c
                .properties(Property.text("title")).multiTenancy(t -> t.enabled(true)).vectorConfig(VectorConfig.selfProvided()));
        shared.tenants.create(Tenant.active("red"), Tenant.active("blue"));
        shared.withTenant("red").data.insert(Map.of("title", "Red company's secret plan"), o -> o.vectors(Vectors.of(new float[] {1, 0, 0})));
        shared.withTenant("blue").data.insert(Map.of("title", "Blue company's price list"), o -> o.vectors(Vectors.of(new float[] {1, 0, 0})));
        story.say("red asks for everything:  " + titles(shared.withTenant("red").query.nearVector(new float[] {1, 0, 0}, q -> q.limit(10))));
        story.say("blue asks for everything: " + titles(shared.withTenant("blue").query.nearVector(new float[] {1, 0, 0}, q -> q.limit(10))));
    }

    private static void add(CollectionHandle<Map<String, Object>> articles, String title, String body, int since, float... meaning) throws IOException {
        articles.data.insert(Map.of("title", title, "body", body, "since", since), o -> o.vectors(Vectors.of(meaning)));
    }

    private static List<String> titles(QueryResponse<Map<String, Object>> found) {
        return found.objects().stream().map(o -> String.valueOf(o.properties().get("title"))).toList();
    }
}
