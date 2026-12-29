package com.jk.explore.infra.kubernetes;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

/** A dangerous coast needs three lamps that never go out. Somebody has to watch them, all the time. */
public final class LighthouseCoast {

    private final Story story = new Story();
    private final Cluster cluster;

    private LighthouseCoast(Cluster cluster) {
        this.cluster = cluster;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (Cluster cluster = new Cluster("coast")) {
            LighthouseCoast coast = new LighthouseCoast(cluster);
            coast.night();
            return coast.story.text();
        }
    }

    private void night() throws Exception {
        story.moment("THE WISH");
        cluster.kubectl("apply", "-f", "/story/lamps.yaml");
        settled();
        story.say("written down: three lamps, burning now: " + burning().size());

        story.moment("A LAMP GOES OUT");
        List<String> before = burning();
        cluster.kubectl("delete", "pod", before.getFirst());
        settled();
        List<String> after = burning();
        story.say("one lamp falls into the sea, a little later burning: " + after.size());
        story.say("lamps with a new name: " + after.stream().filter(name -> !before.contains(name)).count());

        story.moment("ONE NAME FOR ALL OF THEM");
        String address = cluster.kubectl("get", "service", "coast", "-o", "jsonpath={.spec.clusterIP}");
        Set<String> seen = new TreeSet<>();
        for (String light : cluster.run("sh", "-c", "for i in $(seq 60); do wget -q -T 5 -O- http://" + address + "/; done").split("\n")) {
            seen.add(light.split(" ")[0]);
        }
        story.say("ships only know \"coast\", 60 looks were answered by lamps: " + seen.size());

        story.moment("A STORM IS COMING");
        cluster.kubectl("scale", "deployment/lamp", "--replicas=5");
        settled();
        story.say("the wish is changed to five, burning now: " + burning().size());

        story.moment("A NEW COLOUR, WITHOUT DARKNESS");
        CompletableFuture<String> ship = CompletableFuture.supplyAsync(() -> watchFromShip(address));
        cluster.kubectl("patch", "configmap", "light", "-p", "{\"data\":{\"colour\":\"green\"}}");
        cluster.kubectl("rollout", "restart", "deployment/lamp");
        settled();
        cluster.run("touch", "/tmp/harbour");
        String[] log = ship.get().split(" ");
        story.say("the lamps are exchanged one by one, the light is now: " + look(address));
        story.say("a ship looked all the time, more than 50 times: " + (Integer.parseInt(log[0]) > 50) + ", dark moments: " + log[1]);

        story.moment("A BROKEN DELIVERY");
        cluster.kubectl("set", "image", "deployment/lamp", "lamp=busybox:no-such-lamp");
        waitFor("the first broken lamp", () -> cluster.kubectl("get", "pods", "-l", "app=lamp").contains("ImagePull"));
        story.say("the new lamps cannot be lit, old ones still burning: " + burning().size());
        cluster.kubectl("rollout", "undo", "deployment/lamp");
        settled();
        story.say("back to the last good ones, burning now: " + burning().size());

        story.moment("A LAMP THAT IS STUCK");
        String stuck = burning().getFirst();
        cluster.kubectl("exec", stuck, "--", "rm", "/tmp/www/index.html");
        waitFor("a new start", () -> restarts(stuck).equals("1"));
        settled();
        story.say("it stands there but gives no light, new starts: " + restarts(stuck));
        story.say("burning now: " + burning().size());
    }

    /** Looks at the coast without a break until the ship is in the harbour: "looks dark". */
    private String watchFromShip(String address) {
        try {
            return cluster.run("sh", "-c", "n=0; dark=0; while [ ! -e /tmp/harbour ]; do n=$((n+1)); "
                    + "wget -q -T 3 -O /dev/null http://" + address + "/ || dark=$((dark+1)); usleep 100000; done; echo $n $dark");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private String look(String address) throws Exception {
        return cluster.run("wget", "-q", "-T", "5", "-O-", "http://" + address + "/").split(" ")[1];
    }

    /** Waits until the wish has come true, and the old lamps are gone. */
    private void settled() throws Exception {
        cluster.kubectl("rollout", "status", "deployment/lamp", "--timeout=120s");
        String wish = cluster.kubectl("get", "deployment", "lamp", "-o", "jsonpath={.spec.replicas}");
        waitFor("only the wanted lamps", () -> names().size() == Integer.parseInt(wish) && burning().size() == names().size());
    }

    private List<String> names() throws Exception {
        return words(cluster.kubectl("get", "pods", "-l", "app=lamp", "-o", "jsonpath={.items[*].metadata.name}"));
    }

    /** The lamps that are ready to be looked at. */
    private List<String> burning() throws Exception {
        return words(cluster.kubectl("get", "pods", "-l", "app=lamp", "-o",
                "jsonpath={.items[?(@.status.containerStatuses[0].ready==true)].metadata.name}"));
    }

    private String restarts(String lamp) throws Exception {
        return cluster.kubectl("get", "pod", lamp, "-o", "jsonpath={.status.containerStatuses[0].restartCount}");
    }

    private static List<String> words(String text) {
        return Arrays.stream(text.split("\\s+")).filter(word -> !word.isEmpty()).sorted().toList();
    }

    private static void waitFor(String what, Check check) throws Exception {
        long end = System.nanoTime() + 90_000_000_000L;
        while (!check.isTrue()) {
            if (System.nanoTime() > end) {
                throw new IllegalStateException("Waited too long for: " + what);
            }
            Thread.sleep(300);
        }
    }

    /** Something that may not be true yet. */
    private interface Check {
        boolean isTrue() throws Exception;
    }
}
