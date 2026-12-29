package com.jk.explore.infra.argocd;

import java.util.List;
import java.util.concurrent.Callable;

/** The cluster with Argo CD in it, a small git server for the drawings, and an empty stage. */
final class Theatre implements AutoCloseable {

    private static final String ARGO = "https://raw.githubusercontent.com/argoproj/argo-cd/v3.6.7/manifests/core-install.yaml";

    private final Cluster cluster;

    Theatre() throws Exception {
        cluster = new Cluster();
        cluster.kubectl("create", "namespace", "argocd");
        // The core parts only: no web page and no login. The part for many clusters is not needed either.
        cluster.kubectl("apply", "-n", "argocd", "--server-side", "-f", ARGO);
        cluster.kubectl("scale", "-n", "argocd", "deployment/argocd-applicationset-controller", "--replicas=0");
        cluster.kubectl("apply", "-f", "/lab/drawings.yaml");
        for (String part : List.of("deployment/argocd-redis", "deployment/argocd-repo-server", "deployment/drawings",
                "statefulset/argocd-application-controller")) {
            cluster.kubectl("rollout", "status", "-n", "argocd", part, "--timeout=420s");
        }
    }

    /** The designer puts a drawing into git. Each prop of the stage is one small Kubernetes object. */
    void draw(String message, String... props) throws Exception {
        StringBuilder script = new StringBuilder("cd /tmp/repos/stage && rm -f *.yaml");
        for (String prop : props) {
            String[] parts = prop.split("=");
            script.append(" && printf '%s' '").append(object(parts[0], parts[1])).append("' > ").append(parts[0]).append(".yaml");
        }
        git(script + " && git add -A && git commit -q -m '" + message + "'");
    }

    static String object(String name, String colour) {
        return "{\"apiVersion\":\"v1\",\"kind\":\"ConfigMap\",\"metadata\":{\"name\":\"" + name + "\"},\"data\":{\"colour\":\""
                + colour + "\"}}";
    }

    /** Takes the newest drawing back, with a new entry in the history. */
    void takeBack() throws Exception {
        git("cd /tmp/repos/stage && git revert --no-edit HEAD");
    }

    String history() throws Exception {
        return git("cd /tmp/repos/stage && git log --format=%s | wc -l").strip();
    }

    private String git(String script) throws Exception {
        return cluster.kubectl("exec", "-n", "argocd", "deployment/drawings", "--", "sh", "-c", script);
    }

    void startArgo() throws Exception {
        cluster.kubectl("apply", "-f", "/lab/stage.yaml");
    }

    /** Argo CD looks at git every few minutes by itself. The story does not want to wait, so it asks it to look now. */
    void lookNow() throws Exception {
        cluster.kubectl("annotate", "application", "stage", "-n", "argocd", "argocd.argoproj.io/refresh=normal", "--overwrite");
    }

    /** What really stands on the stage, like "chair=red, table=brown". */
    String stage() throws Exception {
        String props = cluster.kubectl("get", "configmap", "-n", "stage", "-o",
                "jsonpath={range .items[?(@.metadata.name!=\"kube-root-ca.crt\")]}{.metadata.name}={.data.colour} {end}");
        return props.isBlank() ? "empty" : String.join(", ", props.strip().split(" "));
    }

    void somebodyPaints(String prop, String colour) throws Exception {
        cluster.kubectl("patch", "configmap", prop, "-n", "stage", "-p", "{\"data\":{\"colour\":\"" + colour + "\"}}");
    }

    void somebodyTakes(String prop) throws Exception {
        cluster.kubectl("delete", "configmap", prop, "-n", "stage");
    }

    /** Synced, OutOfSync, or an error message from the last attempt. */
    String argoSays() throws Exception {
        return cluster.kubectl("get", "application", "stage", "-n", "argocd", "-o",
                "jsonpath={.status.sync.status} {.status.operationState.phase} {.status.operationState.message}");
    }

    static void waitUntil(Callable<Boolean> done, Callable<String> now) throws Exception {
        for (int i = 0; i < 240; i++) {
            if (done.call()) {
                return;
            }
            Thread.sleep(500);
        }
        throw new IllegalStateException("still " + now.call());
    }

    void waitForStage(String expected) throws Exception {
        waitUntil(() -> stage().equals(expected), () -> stage() + " / " + argoSays());
    }

    @Override
    public void close() {
        cluster.close();
    }
}
