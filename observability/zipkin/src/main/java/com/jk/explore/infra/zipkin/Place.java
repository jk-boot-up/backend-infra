package com.jk.explore.infra.zipkin;

import brave.Span;
import brave.Tracer;
import brave.Tracing;
import brave.propagation.B3Propagation;
import brave.propagation.TraceContext;
import brave.propagation.TraceContextOrSamplingFlags;
import brave.sampler.Sampler;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import zipkin2.reporter.brave.AsyncZipkinSpanHandler;

/** One place a parcel goes through. It stamps the parcel and hands it to the next place. */
final class Place implements AutoCloseable {

    private static final HttpClient VAN = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    private final String name;
    private final Place next;
    private final HttpServer server;
    private final Tracing tracing;
    private final TraceContext.Extractor<Headers> readStamp;
    private final TraceContext.Injector<HttpRequest.Builder> writeStamp;
    private volatile String lastNumber = "";
    private volatile boolean broken;

    Place(String name, Place next, AsyncZipkinSpanHandler zipkin) throws IOException {
        this.name = name;
        this.next = next;
        this.tracing = Tracing.newBuilder().localServiceName(name).sampler(Sampler.ALWAYS_SAMPLE).addSpanHandler(zipkin)
                .propagationFactory(B3Propagation.FACTORY).build();
        this.readStamp = tracing.propagation().extractor(Headers::getFirst);
        this.writeStamp = tracing.propagation().injector(HttpRequest.Builder::setHeader);
        this.server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", exchange -> {
            Span step = arrive(exchange.getRequestHeaders());
            lastNumber = step.context().traceIdString();
            int status = work(step);
            step.finish();
            byte[] body = lastNumber.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
    }

    /** Continues the journey if the parcel has a number already, or starts a new one. */
    private Span arrive(Headers headers) {
        Tracer tracer = tracing.tracer();
        TraceContextOrSamplingFlags stamp = readStamp.extract(headers);
        Span step = stamp.context() != null ? tracer.joinSpan(stamp.context()) : tracer.nextSpan(stamp);
        return step.kind(Span.Kind.SERVER).name("handle parcel").start();
    }

    private int work(Span step) {
        if (broken) {
            step.tag("error", "flat tyre");
            return 500;
        }
        return next == null ? 200 : handOver(step);
    }

    private int handOver(Span step) {
        Span call = tracing.tracer().newChild(step.context()).kind(Span.Kind.CLIENT).name("hand over").remoteServiceName(next.name).start();
        HttpRequest.Builder request = HttpRequest.newBuilder(next.address());
        writeStamp.inject(call.context(), request);
        try {
            int status = VAN.send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
            if (status >= 400) {
                call.tag("error", "the next place failed");
                step.tag("error", "the next place failed");
            }
            return status;
        } catch (IOException e) {
            call.error(e);
            return 500;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 500;
        } finally {
            call.finish();
        }
    }

    URI address() {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/");
    }

    String lastNumber() {
        return lastNumber;
    }

    void breakDown() {
        broken = true;
    }

    @Override
    public void close() {
        server.stop(0);
        tracing.close();
    }
}
