package com.jk.explore.infra.redis;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.StreamEntryID;
import redis.clients.jedis.params.XAutoClaimParams;
import redis.clients.jedis.params.XReadGroupParams;
import redis.clients.jedis.resps.StreamEntry;

/** A line of orders waiting to be packed (a stream), shared by a team of packers. */
public final class OrderLine {

    private static final String KEY = "orders";
    private static final String TEAM = "packers";

    private final RedisClient redis;

    public OrderLine(RedisClient redis) {
        this.redis = redis;
        redis.xgroupCreate(KEY, TEAM, new StreamEntryID("0-0"), true);
    }

    public void add(String order) {
        redis.xadd(KEY, StreamEntryID.NEW_ENTRY, Map.of("order", order));
    }

    public long length() {
        return redis.xlen(KEY);
    }

    /** Hands the next new order to this packer. */
    public Optional<StreamEntry> next(String packer) {
        var answer = redis.xreadGroup(TEAM, packer, XReadGroupParams.xReadGroupParams().count(1),
                Map.of(KEY, StreamEntryID.XREADGROUP_UNDELIVERED_ENTRY));
        return answer == null || answer.isEmpty() ? Optional.empty() : Optional.of(answer.getFirst().getValue().getFirst());
    }

    /** The packer says: this one is finished. */
    public void done(StreamEntry entry) {
        redis.xack(KEY, TEAM, entry.getID());
    }

    public long unfinished() {
        return redis.xpending(KEY, TEAM).getTotal();
    }

    /** Gives a packer the orders that others took and never finished. */
    public List<StreamEntry> takeOver(String packer) {
        return redis.xautoclaim(KEY, TEAM, packer, 0, new StreamEntryID("0-0"), XAutoClaimParams.xAutoClaimParams()).getValue();
    }
}
