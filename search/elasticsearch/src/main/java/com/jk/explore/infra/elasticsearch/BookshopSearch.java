package com.jk.explore.infra.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import java.io.IOException;
import java.util.List;
import org.testcontainers.containers.wait.strategy.Wait;

/** The search box of an online bookshop. */
public final class BookshopSearch {

    static final String IMAGE = "elasticsearch:9.6.0";

    private BookshopSearch() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 900, 9200)
                .withEnv("discovery.type", "single-node").withEnv("xpack.security.enabled", "false")
                .withEnv("xpack.ml.enabled", "false").withEnv("ES_JAVA_OPTS", "-Xms384m -Xmx384m")
                .withEnv("cluster.routing.allocation.disk.threshold_enabled", "false")
                .waitingFor(Wait.forHttp("/_cluster/health?wait_for_status=green&timeout=60s").forPort(9200)
                        .withStartupTimeout(java.time.Duration.ofMinutes(2)))) {
            server.start();
            try (ElasticsearchClient search = ElasticsearchClient.of(c -> c.host("http://127.0.0.1:" + server.getMappedPort(9200)))) {
                shop(story, search);
            }
        }
        return story.text();
    }

    private static void shop(Story story, ElasticsearchClient search) throws IOException {
        story.moment("PUTTING BOOKS ON THE SHELF");
        search.indices().create(i -> i.index("books").settings(s -> s.numberOfReplicas("0")).mappings(m -> m
                .properties("title", p -> p.text(t -> t.analyzer("english").fields("typed", f -> f.searchAsYouType(y -> y))))
                .properties("about", p -> p.text(t -> t.analyzer("english")))
                .properties("kind", p -> p.keyword(k -> k))
                .properties("price", p -> p.integer(n -> n))));
        List<Book> books = List.of(
                new Book("The Small Garden", "Grow vegetables on a balcony", "nature", 18),
                new Book("Cook Something Easy", "Forty dinners for busy people", "food", 25),
                new Book("Bread at Home", "Baking and cooking with flour, water and time", "food", 15),
                new Book("Murder in the Garden", "A detective finds more than roses", "crime", 12),
                new Book("The Night Train", "A detective cannot sleep", "crime", 9));
        for (Book book : books) {
            search.index(i -> i.index("books").document(book));
        }
        search.indices().refresh(r -> r.index("books"));
        story.say("books on the shelf: " + search.count(c -> c.index("books")).count());

        story.moment("\"COOKING\" FINDS \"COOK\"");
        story.say("a customer types cooking: " + titles(find(search, text("cooking", null))));

        story.moment("\"GARDN\"");
        story.say("exactly as typed: " + titles(find(search, text("gardn", null))));
        story.say("one mistake forgiven: " + titles(find(search, text("gardn", "AUTO"))).size() + " books, about gardens");

        story.moment("THE BEST ANSWER FIRST");
        story.say("train detective: " + titles(find(search, text("train detective", null))));

        story.moment("UNDER 20, PLEASE");
        Query cheapFood = Query.of(q -> q.bool(b -> b
                .must(text("cook", null))
                .filter(f -> f.range(r -> r.number(n -> n.field("price").lt(20.0))))
                .filter(f -> f.term(t -> t.field("kind").value("food")))));
        story.say("cook, in food, under 20: " + titles(find(search, cheapFood)));

        story.moment("HOW MANY OF EACH KIND?");
        var kinds = search.search(s -> s.index("books").size(0).aggregations("kinds", a -> a.terms(t -> t.field("kind"))), Void.class)
                .aggregations().get("kinds").sterms().buckets().array();
        kinds.forEach(k -> story.say(k.key().stringValue() + ": " + k.docCount()));

        story.moment("WHILE YOU TYPE");
        story.say("mur... : " + titles(find(search, Query.of(q -> q.matchPhrasePrefix(m -> m.field("title.typed").query("mur"))))));

        story.moment("WHERE IS MY NEW BOOK?");
        search.indices().putSettings(p -> p.index("books").settings(s -> s.refreshInterval(t -> t.time("-1"))));
        Book fresh = new Book("Whales", "Life in the deep sea", "nature", 30);
        search.index(i -> i.index("books").id("whales").document(fresh));
        story.say("searched at once: " + titles(find(search, text("whales", null))));
        story.say("asked for by its number: " + search.get(g -> g.index("books").id("whales"), Book.class).source().title());
        search.index(i -> i.index("books").id("whales").document(fresh).refresh(Refresh.True));
        story.say("searched after a refresh: " + titles(find(search, text("whales", null))));
    }

    /** Looks in the title and the description, and counts the title three times as much. */
    private static Query text(String words, String forgive) {
        return Query.of(q -> q.multiMatch(m -> {
            m.query(words).fields("title^3", "about");
            return forgive == null ? m : m.fuzziness(forgive);
        }));
    }

    private static SearchResponse<Book> find(ElasticsearchClient search, Query query) throws IOException {
        return search.search(s -> s.index("books").query(query), Book.class);
    }

    private static List<String> titles(SearchResponse<Book> found) {
        return found.hits().hits().stream().map(h -> h.source().title()).toList();
    }
}
