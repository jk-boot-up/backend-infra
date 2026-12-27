package com.jk.explore.infra.opensearch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.hc.core5.http.HttpHost;
import org.opensearch.client.json.JsonData;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.DistanceUnit;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch._types.SortOrder;
import org.opensearch.client.opensearch._types.query_dsl.FieldValueFactorModifier;
import org.opensearch.client.opensearch._types.query_dsl.Query;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.testcontainers.containers.wait.strategy.Wait;

/** A website for holiday homes. */
public final class HolidayHomes {

    static final String IMAGE = "opensearchproject/opensearch:3.10.1";

    private HolidayHomes() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 900, 9200)
                .withEnv("discovery.type", "single-node").withEnv("DISABLE_SECURITY_PLUGIN", "true")
                .withEnv("DISABLE_INSTALL_DEMO_CONFIG", "true").withEnv("OPENSEARCH_JAVA_OPTS", "-Xms384m -Xmx384m")
                .withEnv("cluster.routing.allocation.disk.threshold_enabled", "false")
                .waitingFor(Wait.forHttp("/_cluster/health").forPort(9200).withStartupTimeout(java.time.Duration.ofMinutes(2)))) {
            server.start();
            var transport = ApacheHttpClient5TransportBuilder.builder(new HttpHost("http", "127.0.0.1", server.getMappedPort(9200))).build();
            try (transport) {
                homes(story, new OpenSearchClient(transport));
            }
        }
        return story.text();
    }

    private static void homes(Story story, OpenSearchClient search) throws IOException {
        create(search, "homes-1", "standard");
        search.indices().putAlias(a -> a.index("homes-1").name("homes"));
        List<Home> homes = List.of(
                new Home("Sea View", "Bright flat, two minutes to the beach", "Porto", true, 120, 4.6, new Home.Place(41.150, -8.680)),
                new Home("Old Mill", "Quiet house by the river", "Porto", false, 80, 4.1, new Home.Place(41.140, -8.600)),
                new Home("Pool House", "Quiet garden and a big pool", "Braga", true, 150, 4.9, new Home.Place(41.550, -8.420)),
                new Home("City Room", "Small room above a loud bar", "Porto", false, 45, 3.2, new Home.Place(41.147, -8.611)));
        for (Home home : homes) {
            search.index(i -> i.index("homes").id(home.name()).document(home));
        }
        search.indices().refresh(r -> r.index("homes"));

        story.moment("HOMES NEAR ME");
        SearchResponse<Home> near = search.search(s -> s.index("homes").sort(o -> o.geoDistance(g -> g
                .field("place").location(l -> l.latlon(p -> p.lat(41.149).lon(-8.675))).order(SortOrder.Asc).unit(DistanceUnit.Kilometers))), Home.class);
        near.hits().hits().forEach(h -> story.say(h.source().name() + ", " + Math.round(Double.parseDouble(String.valueOf(plain(h.sort().getFirst())))) + " km"));

        story.moment("WITHIN FIVE KILOMETRES");
        story.say("a circle around the beach: " + names(find(search, Query.of(q -> q.geoDistance(g -> g.field("place")
                .location(l -> l.latlon(p -> p.lat(41.149).lon(-8.675))).distance("5km"))))));

        story.moment("WITH A POOL, AND QUIET");
        Query quietPool = Query.of(q -> q.bool(b -> b
                .must(m -> m.match(t -> t.field("text").query(FieldValue.of("quiet"))))
                .filter(f -> f.term(t -> t.field("pool").value(FieldValue.of(true))))
                .filter(f -> f.range(r -> r.field("price").lte(JsonData.of(200))))));
        story.say("quiet, pool, at most 200: " + names(find(search, quietPool)));

        story.moment("WHY IS THIS ONE FIRST?");
        Query quiet = Query.of(q -> q.match(t -> t.field("text").query(FieldValue.of("quiet"))));
        story.say("just quiet: " + find(search, quiet).hits().hits().size() + " homes");
        Query rated = Query.of(q -> q.functionScore(f -> f.query(quiet)
                .functions(x -> x.fieldValueFactor(v -> v.field("rating").modifier(FieldValueFactorModifier.Square)))));
        story.say("quiet, good ratings first: " + names(find(search, rated)));

        story.moment("PRICES AT A GLANCE");
        var towns = search.search(s -> s.index("homes").size(0).aggregations("towns", a -> a
                        .terms(t -> t.field("town")).aggregations("price", p -> p.avg(v -> v.field("price")))), Home.class)
                .aggregations().get("towns").sterms().buckets().array();
        towns.forEach(t -> story.say(t.key() + ": " + t.docCount() + " homes, average price " + Math.round(t.aggregations().get("price").avg().value())));

        story.moment("REBUILDING WITHOUT CLOSING");
        Query plural = Query.of(q -> q.match(t -> t.field("text").query(FieldValue.of("gardens"))));
        story.say("a guest types gardens, the text says garden: " + names(find(search, plural)));
        create(search, "homes-2", "english");
        search.reindex(r -> r.source(s -> s.index("homes-1")).dest(d -> d.index("homes-2")).refresh(org.opensearch.client.opensearch._types.Refresh.True));
        story.say("a second index is built with English word forms, guests still use the first");
        search.indices().updateAliases(u -> u
                .actions(a -> a.remove(x -> x.index("homes-1").alias("homes")))
                .actions(a -> a.add(x -> x.index("homes-2").alias("homes"))));
        story.say("the name is moved, the same guest now finds: " + names(find(search, plural)));
    }

    private static Object plain(Object value) {
        return value instanceof FieldValue field ? field._get() : value;
    }

    private static void create(OpenSearchClient search, String index, String language) throws IOException {
        search.indices().create(i -> i.index(index).settings(s -> s.numberOfReplicas(0)).mappings(m -> m
                .properties("name", p -> p.keyword(k -> k)).properties("text", p -> p.text(t -> t.analyzer(language)))
                .properties("town", p -> p.keyword(k -> k)).properties("pool", p -> p.boolean_(b -> b))
                .properties("price", p -> p.integer(n -> n)).properties("rating", p -> p.double_(d -> d))
                .properties("place", p -> p.geoPoint(g -> g))));
    }

    private static SearchResponse<Home> find(OpenSearchClient search, Query query) throws IOException {
        return search.search(s -> s.index("homes").query(query), Home.class);
    }

    private static List<String> names(SearchResponse<Home> found) {
        List<String> names = new ArrayList<>();
        found.hits().hits().forEach(h -> names.add(h.source().name()));
        return names;
    }
}
