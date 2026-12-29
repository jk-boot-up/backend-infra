package com.jk.explore.infra.wiremock;

import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/** In a test, the stand-in comes and goes by itself. */
class TideOfficeTest {

    @RegisterExtension
    static final WireMockExtension STAND_IN = WireMockExtension.newInstance().options(wireMockConfig().dynamicPort()).build();

    @Test
    void theDayIsPartOfTheQuestion() throws Exception {
        STAND_IN.stubFor(get(anyUrl()).willReturn(okJson("{\"high\":\"08:10\"}")));
        try (TideOffice office = new TideOffice(STAND_IN.baseUrl())) {
            assertEquals(Optional.of("08:10"), office.highWater("monday"));
        }
        STAND_IN.verify(1, getRequestedFor(urlPathEqualTo("/tide")).withQueryParam("day", equalTo("monday")));
    }

    @Test
    void afterThreeTriesItGivesUp() throws Exception {
        STAND_IN.stubFor(get(anyUrl()).willReturn(serverError()));
        try (TideOffice office = new TideOffice(STAND_IN.baseUrl())) {
            assertEquals(Optional.empty(), office.highWater("monday"));
        }
        STAND_IN.verify(3, getRequestedFor(urlPathEqualTo("/tide")));
    }
}
