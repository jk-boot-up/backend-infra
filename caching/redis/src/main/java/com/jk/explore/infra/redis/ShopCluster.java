package com.jk.explore.infra.redis;

/** Three Redis servers sharing one shop's data, in one container, joined as a cluster. */
public final class ShopCluster implements AutoCloseable {

    private static final int[] PORTS = {7001, 7002, 7003};

    private final RedisServer box = RedisServer.start("--save", "");

    public ShopCluster() {
        try {
            for (int port : PORTS) {
                // The servers talk to each other on a second port that has no password. Binding to loopback keeps it
                // inside this container, which is what lets us acknowledge Redis's safety check for it.
                // A real cluster on several machines should use "tls-cluster yes", or a firewall.
                box.exec("redis-server", "--port", "" + port, "--bind", "127.0.0.1", "--cluster-enabled", "yes",
                        "--cluster-bus-port-protected-mode", "no", "--save", "", "--daemonize", "yes",
                        "--cluster-config-file", "nodes-" + port + ".conf");
            }
            for (int port : PORTS) {
                RedisServer.waitFor(() -> ask(port, "ping").equals("PONG"));
            }
            box.exec("redis-cli", "--cluster", "create", "127.0.0.1:7001", "127.0.0.1:7002", "127.0.0.1:7003", "--cluster-yes");
            for (int port : PORTS) {
                RedisServer.waitFor(() -> ask(port, "cluster", "info").contains("cluster_state:ok"));
            }
        } catch (RuntimeException e) {
            box.close();
            throw e;
        }
    }

    /** Asks one server and shows its answer, even when the answer is "not here". */
    public String ask(int port, String... command) {
        return cli(port, false, command);
    }

    /** Asks one server and follows its directions to the right one, as real clients do. */
    public String askAndFollow(int port, String... command) {
        return cli(port, true, command);
    }

    private String cli(int port, boolean follow, String... command) {
        String[] all = new String[command.length + (follow ? 4 : 3)];
        all[0] = "redis-cli";
        all[1] = "-p";
        all[2] = "" + port;
        if (follow) {
            all[3] = "-c";
        }
        System.arraycopy(command, 0, all, all.length - command.length, command.length);
        return box.exec(all);
    }

    @Override
    public void close() {
        box.close();
    }
}
