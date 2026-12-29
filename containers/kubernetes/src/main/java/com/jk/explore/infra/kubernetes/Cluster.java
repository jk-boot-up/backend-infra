package com.jk.explore.infra.kubernetes;

import com.github.dockerjava.api.model.HostConfig;
import java.util.Map;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** A complete Kubernetes in one container: k3s, a small one, with the parts we do not need switched off. */
final class Cluster implements AutoCloseable {

    private static final String IMAGE = "rancher/k3s:v1.37.4-k3s1";

    private final GenericContainer<?> node;

    /** Starts the cluster and puts a folder of this project into it, under /story. */
    @SuppressWarnings("resource")
    Cluster(String folder) throws Exception {
        node = new GenericContainer<>(DockerImageName.parse(IMAGE))
                .withPrivilegedMode(true)                 // a node starts containers of its own, so it needs this
                .withTmpFs(Map.of("/run", "", "/var/run", ""))
                .withCreateContainerCmdModifier(command -> {
                    HostConfig host = command.getHostConfig();
                    host.withMemory(MEGABYTES * 1024L * 1024L).withMemorySwap(MEGABYTES * 1024L * 1024L);
                })
                .withEnv("GOMEMLIMIT", "450MiB")
                .withCopyFileToContainer(MountableFile.forHostPath(folder), "/story")
                .withCommand("server", "--disable=traefik,servicelb,metrics-server,local-storage", "--disable-cloud-controller",
                        "--disable-helm-controller", "--disable-network-policy",
                        // Kubernetes throws pods out when the disk is over 90 percent full. This one lives for two minutes, so 99 is fine.
                        "--kubelet-arg=eviction-hard=memory.available<50Mi,nodefs.available<1%,imagefs.available<1%")
                .waitingFor(Wait.forSuccessfulCommand("kubectl get serviceaccount default"));
        node.start();
        kubectl("wait", "--for=condition=Ready", "node", "--all", "--timeout=90s");
    }

    private static final int MEGABYTES = 1000;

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

    String containerId() {
        return node.getContainerId();
    }

    @Override
    public void close() {
        node.stop();
    }
}
