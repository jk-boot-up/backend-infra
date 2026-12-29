package com.jk.explore.infra.avro;

import java.util.ArrayList;
import java.util.List;
import org.apache.avro.Schema;
import org.apache.avro.SchemaCompatibility;
import org.apache.avro.SchemaCompatibility.SchemaCompatibilityType;

/** A schema registry in a few lines: it numbers all forms, and refuses a new one that would leave somebody behind. */
final class FormOffice {

    private final List<Schema> forms = new ArrayList<>();

    /** Accepts a form if new readers can read old packets, and old readers can read new packets. Returns its number. */
    int register(Schema form) {
        int known = forms.indexOf(form);
        if (known >= 0) {
            return known + 1;
        }
        for (Schema earlier : forms) {
            if (!canRead(form, earlier) || !canRead(earlier, form)) {
                throw new IllegalArgumentException("not everybody could read this");
            }
        }
        forms.add(form);
        return forms.size();
    }

    Schema form(int number) {
        return forms.get(number - 1);
    }

    static boolean canRead(Schema reader, Schema writer) {
        return SchemaCompatibility.checkReaderWriterCompatibility(reader, writer).getType() == SchemaCompatibilityType.COMPATIBLE;
    }
}
