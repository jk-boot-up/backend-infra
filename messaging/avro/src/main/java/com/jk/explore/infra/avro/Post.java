package com.jk.explore.infra.avro;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericDatumReader;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.io.EncoderFactory;

/** Packs and unpacks. In front of every packet stands only the number of its form, never the form itself. */
final class Post {

    private final FormOffice office;

    Post(FormOffice office) {
        this.office = office;
    }

    byte[] pack(Schema form, Map<String, Object> values) throws IOException {
        GenericRecord packet = new GenericData.Record(form);
        values.forEach(packet::put);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bytes.write(office.register(form));
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(bytes, null);
        new GenericDatumWriter<GenericRecord>(form).write(packet, encoder);
        encoder.flush();
        return bytes.toByteArray();
    }

    /** Reads a packet with the reader's own form. Avro compares both forms and fills in what is missing. */
    GenericRecord unpack(byte[] packet, Schema myForm) throws IOException {
        Schema writtenWith = office.form(packet[0]);
        byte[] content = Arrays.copyOfRange(packet, 1, packet.length);
        return new GenericDatumReader<GenericRecord>(writtenWith, myForm).read(null, DecoderFactory.get().binaryDecoder(content, null));
    }
}
