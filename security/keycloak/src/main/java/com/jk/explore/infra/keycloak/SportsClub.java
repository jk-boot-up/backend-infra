package com.jk.explore.infra.keycloak;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jwt.SignedJWT;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;

/** A sports club with one reception desk for all its programs. */
public final class SportsClub {

    static final String IMAGE = "keycloak/keycloak:26.8.4";
    private static final String APP = "http://127.0.0.1/booked";
    private static final String FORM = "application/x-www-form-urlencoded";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String desk;
    private final String realm;
    private final Story story = new Story();

    private SportsClub(String server) {
        this.realm = server + "/realms/club";
        this.desk = realm + "/protocol/openid-connect";
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (var server = Servers.local(IMAGE, 640, 8080, 9000).withCommand("start-dev", "--import-realm", "--health-enabled=true")
                .withEnv("JAVA_OPTS_KC_HEAP", "-Xms64m -Xmx320m")
                .withCopyToContainer(Transferable.of(read()), "/opt/keycloak/data/import/club.json")
                .waitingFor(Wait.forHttp("/health/ready").forPort(9000).withStartupTimeout(java.time.Duration.ofMinutes(2)))) {
            server.start();
            SportsClub club = new SportsClub("http://127.0.0.1:" + server.getMappedPort(8080));
            club.day();
            return club.story.text();
        }
    }

    private void day() throws Exception {
        story.moment("LOGGING IN AT THE DESK");
        String secret = random();
        String code = login("nora", "story-only-nora", secret);
        story.say("the app sends Nora to the reception desk, Nora types the password there");
        story.say("the app gets a code, and no password: " + (code != null));
        JsonNode passes = trade(code, secret);
        String pass = passes.get("access_token").asText();
        story.say("the app trades the code for a pass: " + !pass.isEmpty());

        story.moment("THE PASS");
        var claims = SignedJWT.parse(pass).getJWTClaimsSet();
        story.say("name: " + claims.getStringClaim("preferred_username") + ", roles: " + GymDoor.roles(claims));
        story.say("valid for minutes: " + (claims.getExpirationTime().getTime() - claims.getIssueTime().getTime()) / 60_000);

        story.moment("THE GYM DOOR");
        GymDoor door = new GymDoor(realm, JWKSet.parse(Http.get(desk + "/certs").body()));
        story.say("Nora at the gym: " + door.open(pass, "member"));
        story.say("Nora at the trainers' room: " + door.open(pass, "trainer"));
        String ottoSecret = random();
        String otto = trade(login("otto", "story-only-otto", ottoSecret), ottoSecret).get("access_token").asText();
        story.say("Otto at the trainers' room: " + door.open(otto, "trainer"));

        story.moment("A FORGED PASS");
        story.say("Otto writes \"trainer\" into the pass: " + door.open(forge(otto), "trainer"));

        story.moment("A STOLEN CODE");
        String stolen = login("nora", "story-only-nora", random());
        story.say("a thief copies a code but does not know the app's secret: " + trade(stolen, random()).get("error").asText());

        story.moment("THE ROBOT");
        String robot = JSON.readTree(Http.send("POST", desk + "/token", "grant_type=client_credentials&client_id=robot&client_secret=story-only-robot",
                "Content-Type", FORM).body()).get("access_token").asText();
        story.say("the cleaning robot at the cleaners' cupboard: " + door.open(robot, "cleaner"));
        story.say("the cleaning robot at the gym: " + door.open(robot, "member"));

        story.moment("GUESSING PASSWORDS");
        for (int i = 0; i < 3; i++) {
            login("otto", "guess-" + i, random());
        }
        story.say("somebody guesses Otto's password three times");
        story.say("then even the right password is refused for a while: " + (login("otto", "story-only-otto", random()) == null));

        story.moment("GOOD NIGHT");
        String refresh = passes.get("refresh_token").asText();
        story.say("Nora logs out: " + Http.send("POST", desk + "/logout", "client_id=booking-app&refresh_token=" + refresh, "Content-Type", FORM).statusCode());
        String again = JSON.readTree(Http.send("POST", desk + "/token", "grant_type=refresh_token&client_id=booking-app&refresh_token=" + refresh,
                "Content-Type", FORM).body()).path("error").asText();
        story.say("the app asks for a new pass with the old session: " + again);
        story.say("the old pass still opens the door until it runs out: " + door.open(pass, "member"));
    }

    /** What a browser does: opens the login page, fills in the form, and is sent back with a code. Null if the login failed. */
    private String login(String name, String password, String secret) throws Exception {
        String challenge = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.US_ASCII)));
        HttpResponse<String> page = Http.get(desk + "/auth?client_id=booking-app&response_type=code&scope=openid&redirect_uri=" + encode(APP)
                + "&state=" + UUID.randomUUID() + "&code_challenge_method=S256&code_challenge=" + challenge);
        String cookies = page.headers().allValues("Set-Cookie").stream().map(c -> c.substring(0, c.indexOf(';'))).collect(Collectors.joining("; "));
        Matcher form = Pattern.compile("action=\"([^\"]+)\"").matcher(page.body());
        if (!form.find()) {
            throw new IllegalStateException("No login form: " + page.statusCode());
        }
        HttpResponse<String> answer = Http.send("POST", form.group(1).replace("&amp;", "&"),
                "username=" + encode(name) + "&password=" + encode(password), "Content-Type", FORM, "Cookie", cookies);
        Matcher code = Pattern.compile("[?&]code=([^&]+)").matcher(answer.headers().firstValue("Location").orElse(""));
        return code.find() ? code.group(1) : null;
    }

    private JsonNode trade(String code, String secret) throws Exception {
        return JSON.readTree(Http.send("POST", desk + "/token", "grant_type=authorization_code&client_id=booking-app&redirect_uri=" + encode(APP)
                + "&code=" + encode(code) + "&code_verifier=" + secret, "Content-Type", FORM).body());
    }

    /** Changes the role inside the pass and leaves the signature as it was. */
    private static String forge(String pass) {
        String[] parts = pass.split("\\.");
        String content = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8).replace("\"member\"", "\"trainer\"");
        return parts[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(content.getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
    }

    private static String random() {
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private static String read() throws IOException {
        try (InputStream in = SportsClub.class.getResourceAsStream("/club.json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
