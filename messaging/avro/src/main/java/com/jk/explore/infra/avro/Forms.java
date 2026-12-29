package com.jk.explore.infra.avro;

import org.apache.avro.Schema;

/** The forms that gardeners use for a packet of seeds. The form changes over the years. */
final class Forms {

    /** The first form: a name, and the number of seeds. */
    static final Schema FIRST = form("""
            {"name": "plant", "type": "string"},
            {"name": "seeds", "type": "int"}""");

    /** A new line with an answer for those who do not know it yet. */
    static final Schema WITH_COLOUR = form("""
            {"name": "plant", "type": "string"},
            {"name": "seeds", "type": "int"},
            {"name": "colour", "type": "string", "default": "unknown"}""");

    /** A new line that everybody has to fill in. Old packets do not have it. */
    static final Schema MUST_HAVE_MONTH = form("""
            {"name": "plant", "type": "string"},
            {"name": "seeds", "type": "int"},
            {"name": "month", "type": "string"}""");

    /** The number of seeds has become a text. */
    static final Schema SEEDS_AS_TEXT = form("""
            {"name": "plant", "type": "string"},
            {"name": "seeds", "type": "string"}""");

    /** A line has a new name, and the form remembers the old one. */
    static final Schema NEW_NAME = form("""
            {"name": "plant", "type": "string"},
            {"name": "amount", "type": "int", "aliases": ["seeds"]},
            {"name": "colour", "type": "string", "default": "unknown"}""");

    private Forms() {
    }

    private static Schema form(String fields) {
        return new Schema.Parser().parse("{\"type\": \"record\", \"name\": \"Packet\", \"fields\": [" + fields + "]}");
    }
}
