package com.jk.explore.infra.eventsourcing;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A village chess club that does not write down the points, but every game. */
public final class ChessClub {

    private ChessClub() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();

        story.moment("ONLY THE RESULT");
        Map<String, Integer> slate = new TreeMap<>(Map.of("Ida", 0, "Max", 0, "Zoe", 0));
        for (String winner : List.of("Ida", "Max", "Ida", "Zoe")) {
            slate.merge(winner, 1, Integer::sum);
        }
        story.say("the slate says " + slate);
        story.say("why does Ida have 2 points? The slate does not know");

        story.moment("WRITE DOWN WHAT HAPPENED");
        Notebook notebook = new Notebook();
        Club club = new Club(notebook);
        List.of("Ida", "Max", "Zoe").forEach(club::join);
        club.won("Ida", "Max");
        club.won("Max", "Zoe");
        club.won("Ida", "Zoe");
        int mistake = club.won("Zoe", "Ida");
        notebook.from(3).forEach(line -> story.say("in the notebook: " + inWords(line)));
        story.say("Ida against Bob, who is no member: " + refused(club) + ", lines in the notebook: " + notebook.size());

        story.moment("COUNT IT AGAIN");
        PointsBoard board = new PointsBoard(notebook);
        board.catchUp();
        story.say("the board, counted from the notebook: " + board.points());
        PointsBoard second = new PointsBoard(notebook);
        second.catchUp();
        story.say("somebody wipes the board, count again: " + second.points());

        story.moment("A NEW QUESTION");
        story.say("nobody thought of this before, but the notebook knows it: " + new RivalsBoard(notebook).wins());

        story.moment("THE BOARD IS A LITTLE LATE");
        club.won("Max", "Ida");
        story.say("Max has just won, the board still says: " + board.points());
        board.catchUp();
        story.say("a moment later:                         " + board.points());

        story.moment("A MISTAKE STAYS IN THE BOOK");
        club.correct(mistake);
        board.catchUp();
        story.say("Zoe never won that game, a new line says so: " + board.points());
        story.say("the wrong line is still there: " + inWords(notebook.at(mistake)));

        story.moment("A PHOTO SAVES TIME");
        for (int i = 0; i < 5000; i++) {
            club.won(i % 2 == 0 ? "Ida" : "Zoe", "Max");
        }
        PointsBoard slow = new PointsBoard(notebook);
        slow.catchUp();
        PointsBoard.Photo photo = slow.photo();
        club.won("Max", "Zoe");
        PointsBoard all = new PointsBoard(notebook);
        all.catchUp();
        PointsBoard quick = new PointsBoard(notebook, photo);
        quick.catchUp();
        story.say("years later, from the beginning: " + all.linesRead() + " lines to read");
        story.say("from last night's photo: " + quick.linesRead() + " line to read, the same result: " + all.points().equals(quick.points()));
        return story.text();
    }

    private static String refused(Club club) {
        try {
            club.won("Ida", "Bob");
            return "accepted";
        } catch (IllegalArgumentException notAllowed) {
            return "refused";
        }
    }

    private static String inWords(Event event) {
        return switch (event) {
            case Event.Joined joined -> joined.player() + " joined";
            case Event.Won won -> won.winner() + " beat " + won.loser();
            case Event.Corrected corrected -> "a correction";
        };
    }
}
