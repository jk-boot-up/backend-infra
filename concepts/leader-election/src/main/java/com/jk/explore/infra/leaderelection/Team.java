package com.jk.explore.infra.leaderelection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A team on a mountain. Who can hear whom changes: a storm, a broken bridge, an empty battery. */
final class Team {

    private final List<Climber> climbers = new ArrayList<>();
    private final Set<String> here = new HashSet<>();

    /** Everybody can hear everybody at first. */
    Team(String... names) {
        for (String name : names) {
            climbers.add(new Climber(name));
            here.add(name);
        }
    }

    Climber get(String name) {
        return climbers.stream().filter(climber -> climber.name().equals(name)).findFirst().orElseThrow();
    }

    /** These can still hear each other. All others are out of reach, and hear only each other. */
    void onlyTogether(String... names) {
        here.clear();
        here.addAll(Set.of(names));
    }

    void everybodyTogether() {
        climbers.forEach(climber -> here.add(climber.name()));
    }

    /** More than half of the whole team, not of those who happen to be here. */
    int needed() {
        return climbers.size() / 2 + 1;
    }

    /** Somebody wants to be the guide and asks everybody who can hear it. */
    int askForVotes(String candidate) {
        Climber climber = get(candidate);
        int round = climber.raiseHand();
        return 1 + collect(climber, round, inReachOf(candidate));
    }

    private int collect(Climber candidate, int round, List<Climber> asked) {
        int votes = 0;
        for (Climber other : asked) {
            votes += other.vote(candidate.name(), round) ? 1 : 0;
        }
        return votes;
    }

    /** Asks, and becomes the guide if more than half of the team agree. */
    boolean elect(String candidate) {
        boolean won = askForVotes(candidate) >= needed();
        if (won) {
            get(candidate).becomeGuide();
            speak(candidate);
        }
        return won;
    }

    /** Two raise their hands in the same moment, and each is heard first by somebody else. Returns both numbers of votes. */
    int[] bothAtOnce(String one, String two, String nearOne, String nearTwo) {
        int roundOne = get(one).raiseHand();
        int roundTwo = get(two).raiseHand();
        int votesOne = 1 + collect(get(one), roundOne, List.of(get(nearOne)));
        int votesTwo = 1 + collect(get(two), roundTwo, List.of(get(nearTwo)));
        votesOne += collect(get(one), roundOne, List.of(get(two), get(nearTwo)));
        votesTwo += collect(get(two), roundTwo, List.of(get(one), get(nearOne)));
        return new int[] {votesOne, votesTwo};
    }

    /** The guide says "follow me". Whoever knows a newer round says so, and the old guide steps down. */
    void speak(String guide) {
        Climber speaker = get(guide);
        for (Climber other : inReachOf(guide)) {
            other.hearOfRound(speaker.round());
            speaker.hearOfRound(other.round());
        }
    }

    List<String> guides() {
        return climbers.stream().filter(Climber::isGuide).map(Climber::name).toList();
    }

    private List<Climber> inReachOf(String name) {
        boolean inside = here.contains(name);
        return climbers.stream().filter(climber -> !climber.name().equals(name) && here.contains(climber.name()) == inside).toList();
    }
}
