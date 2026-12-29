package com.jk.explore.infra.wiremock;

/** The sailing teacher decides whether the children go out. When in doubt, they stay in the harbour. */
final class Teacher {

    private final TideOffice office;

    Teacher(TideOffice office) {
        this.office = office;
    }

    String plan(String day) throws InterruptedException {
        return office.highWater(day).map(time -> "we sail at " + time).orElse("we stay in the harbour and tie knots");
    }
}
