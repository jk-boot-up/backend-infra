package com.jk.explore.infra.pact;

import au.com.dius.pact.consumer.ConsumerPactBuilder;
import au.com.dius.pact.consumer.ConsumerPactRunnerKt;
import au.com.dius.pact.consumer.PactVerificationResult;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.model.MockProviderConfig;
import au.com.dius.pact.core.model.FileSource;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.provider.ConsumerInfo;
import au.com.dius.pact.provider.ProviderInfo;
import au.com.dius.pact.provider.ProviderVerifier;
import au.com.dius.pact.provider.VerificationResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** The written agreement: the school writes down what it needs, and the tailor checks that he still delivers it. */
final class Agreement {

    static final String SCHOOL = "dance school";
    static final String TAILOR = "tailor";

    private Agreement() {
    }

    /** What the school needs from a sheet: a size that is a whole number, and a colour that is a text. */
    static RequestResponsePact whatWeNeed() {
        return ConsumerPactBuilder.consumer(SCHOOL).hasPactWith(TAILOR)
                .uponReceiving("the costume of a dancer").path("/costume/Lea").method("GET")
                .willRespondWith().status(200).headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody().integerType("size", 128).stringType("colour", "blue"))
                .toPact();
    }

    /** The school tries its own program against a stand-in that follows the agreement. If that works, it is written to a file. */
    static String practise(Path folder) throws Exception {
        RequestResponsePact pact = whatWeNeed();
        String[] costume = new String[1];
        PactVerificationResult result = ConsumerPactRunnerKt.runConsumerTest(pact, MockProviderConfig.createDefault(PactSpecVersion.V3),
                (standIn, context) -> {
                    costume[0] = Measurements.costumeOf(standIn.getUrl(), "Lea");
                    return null;
                });
        if (!(result instanceof PactVerificationResult.Ok)) {
            throw new IllegalStateException("the school does not follow its own agreement: " + result);
        }
        pact.write(folder.toString(), PactSpecVersion.V3);
        return costume[0];
    }

    static Path file(Path folder) {
        return folder.resolve(SCHOOL + "-" + TAILOR + ".json");
    }

    /** Asks the tailor's real program everything that is in the file, and compares the answers. */
    static List<String> problems(Path folder, int tailorsPort) throws Exception {
        if (!Files.exists(file(folder))) {
            throw new IllegalStateException("there is no agreement yet");
        }
        ProviderInfo tailor = new ProviderInfo(TAILOR);
        tailor.setHost("127.0.0.1");
        tailor.setPort(tailorsPort);
        ConsumerInfo school = new ConsumerInfo(SCHOOL);
        school.setPactSource(new FileSource(file(folder).toFile()));
        tailor.getConsumers().add(school);
        ProviderVerifier verifier = new ProviderVerifier();
        verifier.setReporters(List.of());
        return verifier.verifyProvider(tailor).stream()
                .filter(VerificationResult.Failed.class::isInstance)
                .map(VerificationResult.Failed.class::cast)
                .flatMap(failed -> failed.getFailures().values().stream().flatMap(List::stream))
                .map(String::valueOf)
                .toList();
    }
}
