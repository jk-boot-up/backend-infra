package com.jk.explore.infra.valkey;

import io.valkey.UnifiedJedis;
import io.valkey.params.SetParams;
import io.valkey.resps.Tuple;
import java.util.List;

/** Queue, seat holds and click limits for one concert, all kept in Valkey. */
final class TicketShop {

    private static final String LINE = "concert:line";

    /** Sells the seat only if this fan still holds it. Runs as one step inside Valkey. */
    private static final String SELL = """
            if redis.call('GET', KEYS[1]) ~= ARGV[1] then return 0 end
            redis.call('DEL', KEYS[1])
            redis.call('HSET', KEYS[2], ARGV[2], ARGV[1])
            return 1
            """;

    private final UnifiedJedis valkey;

    TicketShop(UnifiedJedis valkey) {
        this.valkey = valkey;
    }

    /** Joining twice does not lose the place: the first arrival time stays. */
    void joinLine(String fan, long arrivedAt) {
        valkey.zadd(LINE, arrivedAt, fan, io.valkey.params.ZAddParams.zAddParams().nx());
    }

    /** How many people are in front of this fan. */
    long peopleAhead(String fan) {
        return valkey.zrank(LINE, fan);
    }

    List<String> letIn(int count) {
        return valkey.zpopmin(LINE, count).stream().map(Tuple::getElement).toList();
    }

    boolean hold(String seat, String fan, long millis) {
        return valkey.set("hold:" + seat, fan, SetParams.setParams().nx().px(millis)) != null;
    }

    boolean pay(String seat, String fan) {
        return Long.valueOf(1).equals(valkey.eval(SELL, List.of("hold:" + seat, "concert:sold"), List.of(fan, seat)));
    }

    String ownerOf(String seat) {
        return valkey.hget("concert:sold", seat);
    }

    /** At most this many clicks in each window of ten seconds. */
    boolean mayClick(String visitor, int limit) {
        String key = "clicks:" + visitor;
        long clicks = valkey.incr(key);
        if (clicks == 1) {
            valkey.expire(key, 10);
        }
        return clicks <= limit;
    }
}
