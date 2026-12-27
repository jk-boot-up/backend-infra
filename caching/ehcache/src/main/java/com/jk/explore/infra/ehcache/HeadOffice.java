package com.jk.explore.infra.ehcache;

import java.util.Map;
import java.util.TreeMap;
import org.ehcache.spi.loaderwriter.CacheLoaderWriter;

/** Holds the official rates. Ehcache calls it when a rate is missing or changed. */
final class HeadOffice implements CacheLoaderWriter<String, String> {

    private final Map<String, String> rates = new TreeMap<>();
    private int questions;

    void publish(String currency, String rate) {
        rates.put(currency, rate);
    }

    @Override
    public String load(String currency) {
        questions++;
        return rates.get(currency);
    }

    @Override
    public void write(String currency, String rate) {
        rates.put(currency, rate);
    }

    @Override
    public void delete(String currency) {
        rates.remove(currency);
    }

    String officialRate(String currency) {
        return rates.get(currency);
    }

    int questions() {
        return questions;
    }
}
