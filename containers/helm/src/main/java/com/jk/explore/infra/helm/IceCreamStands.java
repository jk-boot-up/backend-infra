package com.jk.explore.infra.helm;

import java.util.List;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** A family opens ice cream stands all over the city. They all follow one recipe, and each has its own flavour. */
public final class IceCreamStands {

    private static final String HELM = "alpine/helm:4.3.3";

    private final Story story = new Story();
    private final Cluster cluster;
    private final GenericContainer<?> helm;

    private IceCreamStands(Cluster cluster, GenericContainer<?> helm) {
        this.cluster = cluster;
        this.helm = helm;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (Cluster cluster = new Cluster("stand"); GenericContainer<?> helm = helmNextTo(cluster)) {
            helm.start();
            IceCreamStands family = new IceCreamStands(cluster, helm);
            family.summer();
            return family.story.text();
        }
    }

    /** The helm command in its own container. It shares the network of the cluster, so it finds it on 127.0.0.1. */
    private static GenericContainer<?> helmNextTo(Cluster cluster) throws Exception {
        return new GenericContainer<>(DockerImageName.parse(HELM))
                .withNetworkMode("container:" + cluster.containerId())
                .withCreateContainerCmdModifier(command -> {
                    command.withEntrypoint("tail", "-f", "/dev/null");
                    command.getHostConfig().withMemory(160L * 1024 * 1024).withMemorySwap(160L * 1024 * 1024);
                })
                .withEnv("KUBECONFIG", "/keys")
                .withCopyFileToContainer(MountableFile.forHostPath("stand"), "/stand")
                .withCopyToContainer(Transferable.of(cluster.run("cat", "/etc/rancher/k3s/k3s.yaml"), 0600), "/keys");
    }

    private void summer() throws Exception {
        story.moment("WHAT IS IN THE RECIPE?");
        List<String> kinds = helm("template", "harbour", "/stand").lines().filter(line -> line.startsWith("kind: ")).map(line -> line.substring(6)).sorted().toList();
        story.say("one short recipe writes for us: " + String.join(", ", kinds));

        story.moment("THE FIRST STAND");
        helm("install", "harbour", "/stand", "--set", "flavour=lemon", "--wait");
        story.say("the stand at the harbour sells: " + flavour("harbour"));

        story.moment("ANOTHER STAND, THE SAME RECIPE");
        helm("install", "station", "/stand", "--set", "flavour=chocolate,sellers=2", "--wait");
        story.say("the stand at the station sells: " + flavour("station") + ", sellers: " + sellers("station"));
        story.say("the harbour still sells: " + flavour("harbour") + ", sellers: " + sellers("harbour"));

        story.moment("A FLAVOUR NOBODY KNOWS");
        ExecResult wrong = helm.execInContainer("helm", "upgrade", "harbour", "/stand", "--set", "flavour=sardine", "--wait");
        story.say("somebody writes \"sardine\": " + (wrong.getExitCode() == 0 ? "DONE" : "REFUSED, not in the recipe"));
        story.say("the harbour still sells: " + flavour("harbour"));

        story.moment("A NEW FLAVOUR");
        helm("upgrade", "harbour", "/stand", "--set", "flavour=vanilla", "--wait");
        oldSellersLeft("harbour");
        story.say("the harbour now sells: " + flavour("harbour") + ", page in the diary: " + page("harbour"));

        story.moment("THE GUESTS WANT LEMON BACK");
        helm("rollback", "harbour", "1", "--wait");
        oldSellersLeft("harbour");
        story.say("back to page 1, the harbour sells: " + flavour("harbour"));
        story.say("that is written down too, page in the diary: " + page("harbour"));

        story.moment("SUMMER IS OVER");
        helm("uninstall", "station", "--wait");
        story.say("the station closes, pieces left behind: " + cluster.kubectl("get", "deployments,services,configmaps", "-o", "name").lines()
                .filter(name -> name.contains("/station")).count());
        story.say("stands still open: " + helm("list", "--short"));
    }

    /** Helm is done when the new sellers are ready. The old ones may still be packing up, so wait until they have left. */
    private void oldSellersLeft(String stand) throws Exception {
        for (int i = 0; i < 100; i++) {
            String wanted = cluster.kubectl("get", "deployment", stand, "-o", "jsonpath={.spec.replicas}");
            if (cluster.kubectl("get", "pods", "-l", "stand=" + stand, "-o", "name").lines().count() == Integer.parseInt(wanted)) {
                return;
            }
            Thread.sleep(300);
        }
        throw new IllegalStateException("The old sellers of " + stand + " are still there");
    }

    private String flavour(String stand) throws Exception {
        String address = cluster.kubectl("get", "service", stand, "-o", "jsonpath={.spec.clusterIP}");
        return cluster.run("sh", "-c", "for i in 1 2 3 4 5 6 7 8 9 10; do wget -q -T 3 -O- http://" + address + "/ && exit 0; sleep 1; done; exit 1");
    }

    private String sellers(String stand) throws Exception {
        return cluster.kubectl("get", "deployment", stand, "-o", "jsonpath={.status.readyReplicas}");
    }

    /** The number of the newest page in Helm's diary for this stand. */
    private long page(String stand) throws Exception {
        return helm("history", stand).lines().skip(1).count();
    }

    private String helm(String... rest) throws Exception {
        String[] all = new String[rest.length + 1];
        all[0] = "helm";
        System.arraycopy(rest, 0, all, 1, rest.length);
        ExecResult result = helm.execInContainer(all);
        if (result.getExitCode() != 0) {
            throw new IllegalStateException(String.join(" ", all) + "\n" + result.getStdout() + result.getStderr());
        }
        return result.getStdout().strip();
    }
}
