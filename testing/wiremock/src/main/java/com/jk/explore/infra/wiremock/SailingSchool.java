package com.jk.explore.infra.wiremock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.stubbing.Scenario;

/** A sailing school needs the time of high water. For practice, somebody else plays the harbour office. */
public final class SailingSchool {

    private SailingSchool() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        WireMockServer standIn = new WireMockServer(WireMockConfiguration.options().dynamicPort().bindAddress("127.0.0.1")
                .containerThreads(8).jettyAcceptors(1));
        standIn.start();
        try (TideOffice office = new TideOffice("http://127.0.0.1:" + standIn.port())) {
            Teacher teacher = new Teacher(office);
            office.highWater("warm-up");      // The very first call is slow. It should not count in the story.
            standIn.resetAll();

            story.moment("SOMEBODY PLAYS THE OFFICE");
            standIn.stubFor(question("monday").willReturn(okJson("{\"high\": \"14:20\"}")));
            story.say("the stand-in knows Monday: " + teacher.plan("monday"));

            story.moment("WHAT DID WE ASK");
            int questions = standIn.countRequestsMatching(getRequestedFor(urlPathEqualTo("/tide")).build()).getCount();
            int polite = standIn.countRequestsMatching(getRequestedFor(urlPathEqualTo("/tide"))
                    .withHeader("X-School", equalTo("Little Sail")).build()).getCount();
            story.say("questions: " + questions + ", with our name on it: " + polite);

            story.moment("A QUESTION NOBODY PRACTISED");
            story.say("Sunday was never agreed on: " + teacher.plan("sunday"));
            story.say("the stand-in noticed it: " + (standIn.findAllUnmatchedRequests().size() > 0));

            story.moment("A BAD DAY ON PURPOSE");
            standIn.stubFor(question("tuesday").willReturn(aResponse().withStatus(500)));
            story.say("the office says 'something is broken': " + teacher.plan("tuesday"));
            standIn.stubFor(question("wednesday").willReturn(okJson("{\"high\": \"16:00\"}").withFixedDelay(10_000)));
            story.say("the office answers much too late:      " + teacher.plan("wednesday"));
            standIn.stubFor(question("thursday").willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));
            story.say("the office hangs up:                   " + teacher.plan("thursday"));
            standIn.stubFor(question("friday").willReturn(okJson("{\"high\": \"soon\"}")));
            story.say("the office talks nonsense:             " + teacher.plan("friday"));

            story.moment("FIRST NO, THEN YES");
            standIn.stubFor(question("saturday").inScenario("busy").whenScenarioStateIs(Scenario.STARTED)
                    .willReturn(aResponse().withStatus(503)).willSetStateTo("ready"));
            standIn.stubFor(question("saturday").inScenario("busy").whenScenarioStateIs("ready")
                    .willReturn(okJson("{\"high\": \"11:45\"}")));
            story.say("busy at first, we ask again: " + teacher.plan("saturday"));

            story.moment("THE STAND-IN DOES NOT KNOW THE NEWS");
            story.say("our practice still works: " + teacher.plan("monday"));
            standIn.stubFor(question("monday").willReturn(okJson("{\"highWater\": \"14:20\"}")));
            story.say("but the real office has a new form since yesterday: " + teacher.plan("monday"));
        } finally {
            standIn.stop();
        }
        return story.text();
    }

    private static MappingBuilder question(String day) {
        return get(urlPathEqualTo("/tide")).withQueryParam("day", equalTo(day));
    }
}
