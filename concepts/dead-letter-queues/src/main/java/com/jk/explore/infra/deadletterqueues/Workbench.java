package com.jk.explore.infra.deadletterqueues;

/** Where toys are repaired. Some troubles go away by themselves, and others never do. */
final class Workbench {

    private final int glueArrivesAt;

    Workbench(int glueArrivesAt) {
        this.glueArrivesAt = glueArrivesAt;
    }

    void repair(Toy toy, int now) throws Trouble {
        switch (toy.trouble()) {
            case NONE -> { }
            case NO_GLUE_YET -> {
                if (now < glueArrivesAt) {
                    throw new Trouble("no glue", true);
                }
            }
            case NO_ADDRESS -> throw new Trouble("no address", false);
        }
    }

    static final class Trouble extends Exception {

        private static final long serialVersionUID = 1L;

        private final boolean mayGoAway;

        Trouble(String message, boolean mayGoAway) {
            super(message);
            this.mayGoAway = mayGoAway;
        }

        boolean mayGoAway() {
            return mayGoAway;
        }
    }
}
