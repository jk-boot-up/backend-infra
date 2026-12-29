package com.jk.explore.infra.sharding;

/**
 * A fixed number of drawers, many more than offices. A family always belongs to the same drawer, and only the plan
 * says which office holds a drawer. Redis Cluster does the same with its hash slots.
 */
final class DrawerPlan implements Rule {

    private final int[] officeOfDrawer;

    DrawerPlan(int drawers, int offices) {
        officeOfDrawer = new int[drawers];
        for (int drawer = 0; drawer < drawers; drawer++) {
            officeOfDrawer[drawer] = drawer % offices;
        }
    }

    @Override
    public int officeOf(String family) {
        return officeOfDrawer[(int) (Rule.mix(family) % officeOfDrawer.length)];
    }

    /** The new office takes a fair share of drawers, some from each of the others. Returns how many drawers moved. */
    int addOffice(int newOffice) {
        int fairShare = officeOfDrawer.length / (newOffice + 1);
        for (int moved = 0; moved < fairShare; moved++) {
            int giver = moved % newOffice;
            for (int drawer = 0; drawer < officeOfDrawer.length; drawer++) {
                if (officeOfDrawer[drawer] == giver) {
                    officeOfDrawer[drawer] = newOffice;
                    break;
                }
            }
        }
        return fairShare;
    }
}
