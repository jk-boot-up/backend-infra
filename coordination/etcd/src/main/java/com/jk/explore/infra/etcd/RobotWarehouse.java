package com.jk.explore.infra.etcd;

import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.KV;
import io.etcd.jetcd.KeyValue;
import io.etcd.jetcd.Watch;
import io.etcd.jetcd.op.Cmp;
import io.etcd.jetcd.op.CmpTarget;
import io.etcd.jetcd.op.Op;
import io.etcd.jetcd.options.GetOption;
import io.etcd.jetcd.options.PutOption;
import io.etcd.jetcd.options.WatchOption;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.testcontainers.containers.wait.strategy.Wait;

/** A warehouse where robots read their orders from a shared notebook. */
public final class RobotWarehouse {

    static final String IMAGE = "quay.io/coreos/etcd:v3.7.5";

    private RobotWarehouse() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 96, 2379)
                .withCommand("etcd", "--listen-client-urls=http://0.0.0.0:2379", "--advertise-client-urls=http://127.0.0.1:2379")
                .waitingFor(Wait.forHttp("/health").forPort(2379))) {
            server.start();
            try (Client client = Client.builder().endpoints("http://127.0.0.1:" + server.getMappedPort(2379)).build()) {
                day(story, client);
            }
        }
        return story.text();
    }

    private static void day(Story story, Client client) throws Exception {
        KV notebook = client.getKVClient();

        story.moment("WRITING A LINE");
        put(notebook, "/robots/ada/task", "box 12");
        put(notebook, "/robots/bob/task", "box 15");
        put(notebook, "/lights", "on");
        List<KeyValue> robots = notebook.get(bytes("/robots/"), GetOption.builder().isPrefix(true).build()).get().getKvs();
        robots.forEach(line -> story.say(text(line.getKey()) + " = " + text(line.getValue())));

        story.moment("WHAT DID IT SAY BEFORE?");
        long earlier = notebook.get(bytes("/robots/ada/task")).get().getHeader().getRevision();
        put(notebook, "/robots/ada/task", "box 99");
        story.say("ada's task now: " + get(notebook, "/robots/ada/task"));
        story.say("ada's task a moment ago: " + text(notebook.get(bytes("/robots/ada/task"),
                GetOption.builder().withRevision(earlier).build()).get().getKvs().getFirst().getValue()));

        story.moment("\"ROBOTS, LISTEN!\"");
        BlockingQueue<String> heard = new LinkedBlockingQueue<>();
        try (Watch watch = client.getWatchClient();
                Watch.Watcher ignored = watch.watch(bytes("/robots/"), WatchOption.builder().isPrefix(true).withRevision(earlier + 1).build(),
                        news -> news.getEvents().forEach(e -> heard.add(text(e.getKeyValue().getKey()) + " = " + text(e.getKeyValue().getValue()))))) {
            put(notebook, "/robots/bob/task", "come home");
            story.say("a new listener hears what it missed: " + next(heard));
            story.say("and what happens now: " + next(heard));
        }

        story.moment("AN EMPTY BATTERY");
        long lease = client.getLeaseClient().grant(2).get().getID();
        notebook.put(bytes("/awake/cleo"), bytes("yes"), PutOption.builder().withLeaseId(lease).build()).get();
        story.say("robot cleo signs in for 2 seconds: " + awake(notebook));
        client.getLeaseClient().keepAliveOnce(lease).get();
        story.say("she has to keep renewing it. Then her battery is empty.");
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (awake(notebook) > 0 && System.nanoTime() < end) {
            Thread.sleep(100);
        }
        story.say("robots awake now: " + awake(notebook));

        story.moment("TWO ROBOTS, ONE BOX");
        story.say("ada takes box 7: " + take(notebook, "box 7", "ada"));
        story.say("bob takes box 7: " + take(notebook, "box 7", "bob"));
    }

    /** Writes the name only if the line does not exist yet; otherwise tells whose it is. */
    private static String take(KV notebook, String box, String robot) throws Exception {
        ByteSequence line = bytes("/boxes/" + box);
        var answer = notebook.txn()
                .If(new Cmp(line, Cmp.Op.EQUAL, CmpTarget.version(0)))
                .Then(Op.put(line, bytes(robot), PutOption.DEFAULT))
                .Else(Op.get(line, GetOption.DEFAULT))
                .commit().get();
        return answer.isSucceeded() ? "it is yours" : "too late, " + text(answer.getGetResponses().getFirst().getKvs().getFirst().getValue()) + " has it";
    }

    private static long awake(KV notebook) throws Exception {
        return notebook.get(bytes("/awake/"), GetOption.builder().isPrefix(true).build()).get().getCount();
    }

    private static String next(BlockingQueue<String> heard) throws InterruptedException {
        String line = heard.poll(20, TimeUnit.SECONDS);
        if (line == null) {
            throw new IllegalStateException("Nothing was heard");
        }
        return line;
    }

    private static void put(KV notebook, String key, String value) throws Exception {
        notebook.put(bytes(key), bytes(value)).get();
    }

    private static String get(KV notebook, String key) throws Exception {
        return text(notebook.get(bytes(key)).get().getKvs().getFirst().getValue());
    }

    private static ByteSequence bytes(String text) {
        return ByteSequence.from(text, StandardCharsets.UTF_8);
    }

    private static String text(ByteSequence bytes) {
        return bytes.toString(StandardCharsets.UTF_8);
    }
}
