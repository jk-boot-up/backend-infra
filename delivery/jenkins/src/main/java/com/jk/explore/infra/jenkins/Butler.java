package com.jk.explore.infra.jenkins;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Talks to Jenkins over its web address, the same way as a browser. */
final class Butler implements AutoCloseable {

    private static final Pattern CRUMB = Pattern.compile("\"crumb\":\"([^\"]+)\"");
    private static final String NEWS = "NEWS: ";

    private final HttpClient http = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    private final URI address;
    private final String crumb;

    Butler(String address) throws IOException, InterruptedException {
        this.address = URI.create(address);
        // Jenkins gives every visitor a small slip, and only accepts orders that come with it.
        Matcher slip = CRUMB.matcher(get("/crumbIssuer/api/json"));
        if (!slip.find()) {
            throw new IllegalStateException("Jenkins gave us no crumb");
        }
        crumb = slip.group(1);
    }

    /** Creates a pipeline job that has one parameter, the article of the day. */
    void createJob(String name, String jenkinsfile) throws IOException, InterruptedException {
        post("/createItem?name=" + name, """
                <flow-definition>
                  <properties>
                    <hudson.model.ParametersDefinitionProperty>
                      <parameterDefinitions>
                        <hudson.model.StringParameterDefinition><name>ARTICLE</name></hudson.model.StringParameterDefinition>
                      </parameterDefinitions>
                    </hudson.model.ParametersDefinitionProperty>
                  </properties>
                  <definition class="org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition">
                    <script>%s</script>
                    <sandbox>true</sandbox>
                  </definition>
                </flow-definition>
                """.formatted(jenkinsfile.replace("&", "&amp;").replace("<", "&lt;")), "application/xml");
    }

    void start(String job, String article) throws IOException, InterruptedException {
        post("/job/" + job + "/buildWithParameters?ARTICLE=" + URLEncoder.encode(article, StandardCharsets.UTF_8), "",
                "application/x-www-form-urlencoded");
    }

    /** The editor presses the button. */
    void sayYes(String job, int build) throws IOException, InterruptedException {
        post("/job/" + job + "/" + build + "/input/Editor/proceedEmpty", "", "application/x-www-form-urlencoded");
    }

    String waitForLog(String job, int build, Predicate<String> enough) throws IOException, InterruptedException {
        for (int i = 0; i < 240; i++) {
            HttpResponse<String> log = send(HttpRequest.newBuilder(address.resolve("/job/" + job + "/" + build + "/consoleText")).build());
            if (log.statusCode() == 200 && enough.test(log.body())) {
                return log.body();
            }
            Thread.sleep(500);
        }
        throw new IllegalStateException("build " + build + " does not get there: " + get("/job/" + job + "/" + build + "/consoleText"));
    }

    String waitForEnd(String job, int build) throws IOException, InterruptedException {
        return waitForLog(job, build, log -> log.contains("\nFinished: "));
    }

    static List<String> news(String log) {
        return log.lines().filter(line -> line.startsWith(NEWS)).map(line -> line.substring(NEWS.length())).toList();
    }

    static String result(String log) {
        return log.lines().filter(line -> line.startsWith("Finished: ")).findFirst().orElse("Finished: not yet").substring(10);
    }

    String get(String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(address.resolve(path)).build()).body();
    }

    private void post(String path, String body, String type) throws IOException, InterruptedException {
        HttpResponse<String> answer = send(HttpRequest.newBuilder(address.resolve(path)).header("Jenkins-Crumb", crumb)
                .header("Content-Type", type).POST(BodyPublishers.ofString(body)).build());
        if (answer.statusCode() >= 400) {
            throw new IllegalStateException(path + ": " + answer.statusCode() + " " + answer.body());
        }
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        return http.send(request, BodyHandlers.ofString());
    }

    @Override
    public void close() {
        http.close();
    }
}
