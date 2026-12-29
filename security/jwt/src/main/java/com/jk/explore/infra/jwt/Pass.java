package com.jk.explore.infra.jwt;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What stands on a pass: who it is for, how old the child is, and until which minute it is valid. */
record Pass(String child, int age, int validUntil) {

    private static final Pattern CLAIMS = Pattern.compile("\\{\"sub\":\"([A-Za-z]+)\",\"age\":(\\d+),\"exp\":(\\d+)}");

    String json() {
        return "{\"sub\":\"" + child + "\",\"age\":" + age + ",\"exp\":" + validUntil + "}";
    }

    static Pass fromJson(String json) {
        Matcher claims = CLAIMS.matcher(json);
        if (!claims.matches()) {
            throw new IllegalArgumentException("not a pass");
        }
        return new Pass(claims.group(1), Integer.parseInt(claims.group(2)), Integer.parseInt(claims.group(3)));
    }

    /** The middle part of a token can be read by everybody. No key is needed for it. */
    static Pass read(String token) {
        return fromJson(decode(token.split("\\.", -1)[1]));
    }

    static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String encode(String text) {
        return encode(text.getBytes(StandardCharsets.UTF_8));
    }

    static String decode(String text) {
        return new String(Base64.getUrlDecoder().decode(text), StandardCharsets.UTF_8);
    }
}
