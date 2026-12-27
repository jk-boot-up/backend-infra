package com.jk.explore.infra.solr;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;
import org.apache.solr.client.solrj.request.SolrQuery;
import org.apache.solr.client.solrj.request.schema.SchemaRequest;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrInputDocument;
import org.testcontainers.containers.wait.strategy.Wait;

/** A town library puts its catalogue online. */
public final class TownLibrary {

    static final String IMAGE = "solr:10.1.0-slim";
    private static final String CORE = "library";

    private TownLibrary() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 512, 8983).withEnv("SOLR_HEAP", "256m")
                .withCommand("solr-precreate", CORE)
                .waitingFor(Wait.forHttp("/solr/" + CORE + "/admin/ping").forPort(8983).withStartupTimeout(java.time.Duration.ofMinutes(2)))) {
            server.start();
            try (SolrClient solr = new HttpJdkSolrClient.Builder("http://127.0.0.1:" + server.getMappedPort(8983) + "/solr")
                    .withDefaultCollection(CORE).build()) {
                catalogue(story, solr);
            }
        }
        return story.text();
    }

    private static void catalogue(Story story, SolrClient solr) throws SolrServerException, IOException {
        story.moment("DESCRIBING THE BOOKS");
        field(solr, "title", "text_en");
        field(solr, "about", "text_en");
        field(solr, "shelf", "string");
        field(solr, "year", "pint");
        field(solr, "lent", "boolean");
        add(solr, "1", "Sailing Alone", "One woman, one boat, one ocean", "travel", 1998);
        add(solr, "2", "Knots for Sailors", "Forty knots with pictures", "hobby", 2011);
        add(solr, "3", "The Island Doctor", "A doctor sails to work every day", "novel", 2004);
        add(solr, "4", "Trains of the North", "Slow travel through the snow", "travel", 2016);
        solr.commit();
        story.say("five fields described, books added: " + solr.query(new SolrQuery("*:*")).getResults().getNumFound());

        story.moment("SEARCHING BY ANY WORD");
        QueryResponse sail = solr.query(search("sailing"));
        story.say("a reader types sailing: " + titles(sail));

        story.moment("NARROW IT DOWN");
        SolrQuery all = new SolrQuery("*:*");
        all.setFacet(true);
        all.addFacetField("shelf");
        solr.query(all).getFacetField("shelf").getValues().stream()
                .sorted(java.util.Comparator.comparing(c -> c.getName()))
                .forEach(c -> story.say(c.getName() + ": " + c.getCount()));
        SolrQuery travel = search("sailing");
        travel.addFilterQuery("shelf:travel", "year:[1990 TO 2000]");
        story.say("sailing, travel shelf, from the nineties: " + titles(solr.query(travel)));

        story.moment("SHOW ME WHY");
        SolrQuery why = search("doctor");
        why.setHighlight(true);
        why.addHighlightField("about");
        why.setHighlightSimplePre("[").setHighlightSimplePost("]");
        story.say(solr.query(why).getHighlighting().get("3").get("about").getFirst());

        story.moment("ONE BOOK IS LENT");
        SolrInputDocument change = new SolrInputDocument();
        change.addField("id", "2");
        change.addField("lent", Map.of("set", true));
        solr.add(change);
        solr.commit();
        var knots = solr.getById("2");
        story.say(knots.getFieldValue("title") + ": lent = " + knots.getFieldValue("lent") + ", year still " + knots.getFieldValue("year"));

        story.moment("NOT YET PUBLISHED");
        add(solr, "5", "Kites", "Things that fly on a string", "hobby", 2020);
        story.say("a new book is added, readers find: " + titles(solr.query(search("kites"))));
        solr.commit();
        story.say("after the commit, readers find: " + titles(solr.query(search("kites"))));
    }

    private static SolrQuery search(String words) {
        SolrQuery query = new SolrQuery(words);
        query.set("defType", "edismax");
        query.set("qf", "title^3 about");
        return query;
    }

    private static List<String> titles(QueryResponse found) {
        List<String> titles = new ArrayList<>();
        found.getResults().forEach(d -> titles.add((String) d.getFieldValue("title")));
        return titles;
    }

    private static void field(SolrClient solr, String name, String type) throws SolrServerException, IOException {
        new SchemaRequest.AddField(Map.of("name", name, "type", type, "stored", true, "indexed", true, "multiValued", false)).process(solr);
    }

    private static void add(SolrClient solr, String id, String title, String about, String shelf, int year) throws SolrServerException, IOException {
        SolrInputDocument book = new SolrInputDocument();
        book.addField("id", id);
        book.addField("title", title);
        book.addField("about", about);
        book.addField("shelf", shelf);
        book.addField("year", year);
        book.addField("lent", false);
        solr.add(book);
    }
}
