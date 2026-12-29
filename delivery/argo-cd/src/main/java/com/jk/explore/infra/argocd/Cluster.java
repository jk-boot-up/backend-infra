package com.jk.explore.infra.argocd;

import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Volume;
import java.util.Map;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** A complete Kubernetes in one container: k3s, a small one, with the parts we do not need switched off. */
final class Cluster implements AutoCloseable {

    private static final String IMAGE = "rancher/k3s:v1.37.4-k3s1";

    private static final String VOLUME = "infra-argocd-images";

    private final GenericContainer<?> node;

    /** Starts the cluster and puts the files of the lab into it, under /lab. */
    @SuppressWarnings("resource")
    Cluster() throws Exception {
        node = new GenericContainer<>(DockerImageName.parse(IMAGE))
                .withPrivilegedMode(true)                 // a node starts containers of its own, so it needs this
                .withTmpFs(Map.of("/run", "", "/var/run", ""))
                .withCreateContainerCmdModifier(command -> {
                    HostConfig host = command.getHostConfig();
                    host.withMemory(MEGABYTES * 1024L * 1024L).withMemorySwap(MEGABYTES * 1024L * 1024L);
                    // The images of Argo CD are large. They are kept in a volume, so only the first start downloads them.
                    host.withBinds(new Bind(VOLUME, new Volume("/var/lib/rancher/k3s/agent/containerd")));
                })
                .withEnv("GOMEMLIMIT", "450MiB")
                .withCopyFileToContainer(MountableFile.forClasspathResource("lab"), "/lab")
                .withCommand("server", "--disable=traefik,servicelb,metrics-server,local-storage", "--disable-cloud-controller",
                        "--disable-helm-controller", "--disable-network-policy",
                        // On a nearly full disk, Kubernetes throws pods out and deletes images. This cluster lives for a
                        // few minutes only, so it may use the disk until 200 MB are left.
                        "--kubelet-arg=eviction-hard=memory.available<50Mi,nodefs.available<200Mi,imagefs.available<200Mi",
                        "--kubelet-arg=image-gc-high-threshold=100", "--kubelet-arg=image-gc-low-threshold=99")
                .waitingFor(Wait.forSuccessfulCommand("kubectl get serviceaccount default"));
        node.start();
        kubectl("wait", "--for=condition=Ready", "node", "--all", "--timeout=90s");
    }

    private static final int MEGABYTES = 1500;

    /** Runs kubectl inside the node. It has to work. */
    String kubectl(String... rest) throws Exception {
        String[] all = new String[rest.length + 1];
        all[0] = "kubectl";
        System.arraycopy(rest, 0, all, 1, rest.length);
        return run(all);
    }

    String run(String... command) throws Exception {
        ExecResult result = node.execInContainer(command);
        if (result.getExitCode() != 0) {
            throw new IllegalStateException(String.join(" ", command) + "\n" + result.getStdout() + result.getStderr());
        }
        return result.getStdout().strip();
    }

    @Override
    public void close() {
        node.stop();
    }
}
