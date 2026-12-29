package com.jk.explore.infra.springbatch;

/** One line of the file: a house and how much water it used. */
record Reading(int house, int litres) {

    /** Thrown for a line that nobody can read. */
    static final class Unreadable extends RuntimeException {
        private static final long serialVersionUID = 1L;

        Unreadable(String line) {
            super("cannot read: " + line);
        }
    }

    static Reading parse(String line) {
        String[] parts = line.split(";");
        try {
            return new Reading(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        } catch (NumberFormatException e) {
            throw new Unreadable(line);
        }
    }
}
