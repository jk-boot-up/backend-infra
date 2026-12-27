package com.jk.explore.infra.milvus;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.common.ConsistencyLevel;
import io.milvus.v2.common.DataType;
import io.milvus.v2.common.IndexParam;
import io.milvus.v2.service.collection.request.AddFieldReq;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.partition.request.CreatePartitionReq;
import io.milvus.v2.service.vector.request.DeleteReq;
import io.milvus.v2.service.vector.request.InsertReq;
import io.milvus.v2.service.vector.request.QueryReq;
import io.milvus.v2.service.vector.request.SearchReq;
import io.milvus.v2.service.vector.request.data.BaseVector;
import io.milvus.v2.service.vector.request.data.FloatVec;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** A shoe shop where customers search with a photo. */
public final class ShoeShop {

    static final String IMAGE = "milvusdb/milvus:v3.0.8";
    private static final String SHOES = "shoes";
    private static final Gson JSON = new Gson();
    private static final String ETCD = """
            listen-client-urls: http://127.0.0.1:2379
            advertise-client-urls: http://127.0.0.1:2379
            """;

    private ShoeShop() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 1200, 19530, 9091)
                .withEnv("ETCD_USE_EMBED", "true").withEnv("ETCD_DATA_DIR", "/var/lib/milvus/etcd")
                .withEnv("ETCD_CONFIG_PATH", "/milvus/configs/embedEtcd.yaml").withEnv("COMMON_STORAGETYPE", "local")
                .withEnv("DEPLOY_MODE", "STANDALONE")
                .withCopyToContainer(Transferable.of(ETCD), "/milvus/configs/embedEtcd.yaml")
                .withCommand("milvus", "run", "standalone")
                .waitingFor(Wait.forHttp("/healthz").forPort(9091).withStartupTimeout(Duration.ofMinutes(2)))) {
            server.start();
            MilvusClientV2 db = new MilvusClientV2(ConnectConfig.builder().uri("http://127.0.0.1:" + server.getMappedPort(19530)).build());
            try {
                shop(story, db);
            } finally {
                db.close();
            }
        }
        return story.text();
    }

    private static void shop(Story story, MilvusClientV2 db) {
        story.moment("SHOES BECOME NUMBERS");
        CreateCollectionReq.CollectionSchema schema = MilvusClientV2.CreateSchema();
        schema.addField(AddFieldReq.builder().fieldName("name").dataType(DataType.VarChar).maxLength(50).isPrimaryKey(true).build());
        schema.addField(AddFieldReq.builder().fieldName("size").dataType(DataType.Int32).build());
        schema.addField(AddFieldReq.builder().fieldName("price").dataType(DataType.Int32).build());
        schema.addField(AddFieldReq.builder().fieldName("photo").dataType(DataType.FloatVector).dimension(4).build());
        db.createCollection(CreateCollectionReq.builder().collectionName(SHOES).collectionSchema(schema)
                .consistencyLevel(ConsistencyLevel.STRONG)
                .indexParams(List.of(IndexParam.builder().fieldName("photo").indexType(IndexParam.IndexType.HNSW)
                        .metricType(IndexParam.MetricType.L2).build())).build());
        db.createPartition(CreatePartitionReq.builder().collectionName(SHOES).partitionName("summer").build());
        db.createPartition(CreatePartitionReq.builder().collectionName(SHOES).partitionName("winter").build());
        add(db, "summer", shoe("red runner", 42, 90, 9, 1, 9, 2), shoe("red sandal", 38, 40, 9, 0, 3, 1), shoe("white sneaker", 42, 70, 1, 2, 8, 2));
        add(db, "winter", shoe("black boot", 42, 150, 0, 9, 2, 6), shoe("red boot", 40, 160, 9, 8, 2, 5));
        story.say("colour, height, sportiness, shine: 5 shoes in 2 collections");

        story.moment("\"SOMETHING LIKE THIS\"");
        float[] photo = {8, 1, 8, 2};
        story.say("a customer's photo of a red sports shoe: " + find(db, null, "", 2, photo).getFirst());

        story.moment("IN MY SIZE, BELOW 100");
        story.say("size 42, under 100: " + find(db, null, "size == 42 and price < 100", 3, photo).getFirst());

        story.moment("TWO PHOTOS AT ONCE");
        List<List<String>> both = find(db, null, "", 1, photo, new float[] {1, 9, 1, 7});
        story.say("first photo: " + both.get(0) + ", second photo: " + both.get(1));

        story.moment("ONLY THE SUMMER SHELF");
        float[] redBoot = {9, 8, 2, 5};
        story.say("a photo of a red boot, whole shop: " + find(db, null, "", 1, redBoot).getFirst());
        story.say("the same photo, summer only: " + find(db, "summer", "", 1, redBoot).getFirst());

        story.moment("SOLD OUT");
        db.delete(DeleteReq.builder().collectionName(SHOES).filter("name == \"red runner\"").build());
        story.say("the red runner is sold out, the first photo now finds: " + find(db, null, "", 1, photo).getFirst());
        story.say("shoes left: " + db.query(QueryReq.builder().collectionName(SHOES).filter("size > 0").outputFields(List.of("name")).build())
                .getQueryResults().size());
    }

    private static List<List<String>> find(MilvusClientV2 db, String shelf, String filter, int count, float[]... photos) {
        List<BaseVector> searches = new ArrayList<>();
        for (float[] photo : photos) {
            searches.add(new FloatVec(photo));
        }
        return db.search(SearchReq.builder().collectionName(SHOES).annsField("photo").data(searches).limit(count).filter(filter)
                        .partitionNames(shelf == null ? List.of() : List.of(shelf)).build())
                .getSearchResults().stream().map(hits -> hits.stream().map(h -> String.valueOf(h.getId())).toList()).toList();
    }

    private static JsonObject shoe(String name, int size, int price, float... photo) {
        JsonObject shoe = new JsonObject();
        shoe.addProperty("name", name);
        shoe.addProperty("size", size);
        shoe.addProperty("price", price);
        shoe.add("photo", JSON.toJsonTree(photo));
        return shoe;
    }

    private static void add(MilvusClientV2 db, String shelf, JsonObject... shoes) {
        db.insert(InsertReq.builder().collectionName(SHOES).partitionName(shelf).data(List.of(shoes)).build());
    }
}
