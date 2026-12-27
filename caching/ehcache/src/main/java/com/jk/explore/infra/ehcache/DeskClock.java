package com.jk.explore.infra.ehcache;

import java.time.Duration;
import org.ehcache.core.spi.time.TimeSource;
import org.ehcache.core.spi.time.TimeSourceService;
import org.ehcache.spi.service.Service;
import org.ehcache.spi.service.ServiceProvider;

/** A clock that moves only when told to, so the story does not have to wait. */
final class DeskClock implements TimeSourceService {

    private long millis = 1_000_000;

    void pass(Duration time) {
        millis += time.toMillis();
    }

    @Override
    public TimeSource getTimeSource() {
        return () -> millis;
    }

    @Override
    public void start(ServiceProvider<Service> provider) {
        // nothing to start
    }

    @Override
    public void stop() {
        // nothing to stop
    }
}
