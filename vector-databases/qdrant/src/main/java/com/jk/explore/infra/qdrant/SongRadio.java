package com.jk.explore.infra.qdrant;

import static io.qdrant.client.ConditionFactory.match;
import static io.qdrant.client.PointIdFactory.id;
import static io.qdrant.client.QueryFactory.nearest;
import static io.qdrant.client.QueryFactory.recommend;
import static io.qdrant.client.ValueFactory.value;
import static io.qdrant.client.VectorInputFactory.vectorInput;
import static io.qdrant.client.VectorsFactory.vectors;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.WithPayloadSelectorFactory;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;
import io.qdrant.client.grpc.Common.Filter;
import io.qdrant.client.grpc.Points.PointStruct;
import io.qdrant.client.grpc.Points.QueryPoints;
import io.qdrant.client.grpc.Points.RecommendInput;
import java.util.List;
import java.util.Map;
import org.testcontainers.containers.wait.strategy.Wait;

/** An endless radio that plays songs which feel alike. */
public final class SongRadio {

    static final String IMAGE = "qdrant/qdrant:v1.21.0";
    private static final String SONGS = "songs";

    private SongRadio() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 200, 6334, 6333).withEnv("QDRANT__TELEMETRY_DISABLED", "true")
                .waitingFor(Wait.forHttp("/readyz").forPort(6333))) {
            server.start();
            try (QdrantClient db = new QdrantClient(QdrantGrpcClient.newBuilder("127.0.0.1", server.getMappedPort(6334), false).build())) {
                radio(story, db);
            }
        }
        return story.text();
    }

    private static void radio(Story story, QdrantClient db) throws Exception {
        story.moment("SONGS ON THE MAP");
        db.createCollectionAsync(SONGS, VectorParams.newBuilder().setSize(3).setDistance(Distance.Euclid).build()).get();
        db.upsertAsync(SONGS, List.of(
                song(1, "Run Run Run", false, 9, 1, 8), song(2, "Dance Floor", true, 9, 2, 9),
                song(3, "Morning Jog", false, 8, 2, 6), song(4, "Rainy Window", false, 2, 9, 2),
                song(5, "Goodbye Letter", false, 1, 8, 1), song(6, "Angry Drums", true, 8, 5, 10))).get();
        story.say("fast, sad, loud: " + db.countAsync(SONGS).get() + " songs stored");

        story.moment("MORE LIKE THIS");
        story.say("after Run Run Run: " + play(db, like(1).setLimit(2)));

        story.moment("FAMILY MODE");
        Filter family = Filter.newBuilder().addMust(match("explicit", false)).build();
        story.say("the same, nothing explicit: " + play(db, like(1).setFilter(family).setLimit(1)));

        story.moment("LIKE THIS, NOT LIKE THAT");
        QueryPoints.Builder mixed = QueryPoints.newBuilder().setCollectionName(SONGS).setLimit(2).setQuery(recommend(
                RecommendInput.newBuilder().addPositive(vectorInput(id(4))).addNegative(vectorInput(id(1))).build()));
        story.say("like Rainy Window, not like Run Run Run: " + play(db, mixed).getFirst());

        story.moment("CLOSE ENOUGH?");
        QueryPoints.Builder strange = QueryPoints.newBuilder().setCollectionName(SONGS).setQuery(nearest(0f, 0f, 10f)).setLimit(3);
        story.say("slow, happy and very loud: " + play(db, strange).size() + " answers, none of them good");
        story.say("only songs closer than 3: " + play(db, strange.setScoreThreshold(3f)));

        story.moment("THE SONG CHANGES");
        db.setPayloadAsync(SONGS, Map.of("explicit", value(false)), id(2), true, null, null).get();
        story.say("a clean version of Dance Floor arrives");
        story.say("family mode after Run Run Run: " + play(db, like(1).setFilter(family).setLimit(1)));
    }

    /** Starting from a song that is stored already; the song itself is left out of the answer. */
    private static QueryPoints.Builder like(long song) {
        return QueryPoints.newBuilder().setCollectionName(SONGS).setQuery(nearest(id(song)));
    }

    private static List<String> play(QdrantClient db, QueryPoints.Builder question) throws Exception {
        return db.queryAsync(question.setWithPayload(WithPayloadSelectorFactory.enable(true)).build()).get().stream()
                .map(p -> p.getPayloadMap().get("title").getStringValue()).toList();
    }

    private static PointStruct song(long number, String title, boolean explicit, float fast, float sad, float loud) {
        return PointStruct.newBuilder().setId(id(number)).setVectors(vectors(fast, sad, loud))
                .putAllPayload(Map.of("title", value(title), "explicit", value(explicit))).build();
    }
}
