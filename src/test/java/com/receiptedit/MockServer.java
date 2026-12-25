package com.receiptedit;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A scripted local HTTP server: each request gets the next canned answer and is recorded. */
final class MockServer implements AutoCloseable {
    static final class Canned {
        final int status;
        final Map<String, String> headers = new LinkedHashMap<>();
        final byte[] body;

        Canned(int status, String contentType, byte[] body) {
            this.status = status;
            this.headers.put("Content-Type", contentType);
            this.body = body;
        }

        static Canned json(int status, String body) {
            return new Canned(status, "application/json", body.getBytes(StandardCharsets.UTF_8));
        }

        Canned header(String name, String value) {
            headers.put(name, value);
            return this;
        }
    }

    static final class Recorded {
        final String method;
        final String path;
        final Map<String, String> headers;
        final byte[] body;

        Recorded(String method, String path, Map<String, String> headers, byte[] body) {
            this.method = method;
            this.path = path;
            this.headers = headers;
            this.body = body;
        }

        String header(String name) {
            for (Map.Entry<String, String> e : headers.entrySet()) {
                if (e.getKey().equalsIgnoreCase(name)) {
                    return e.getValue();
                }
            }
            return null;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> json() {
            return (Map<String, Object>) Json.parse(new String(body, StandardCharsets.UTF_8));
        }
    }

    private final HttpServer server;
    private final Deque<Canned> script = new ArrayDeque<>();
    private final List<Recorded> seen = new ArrayList<>();

    MockServer(Canned... answers) throws IOException {
        for (Canned c : answers) {
            script.add(c);
        }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            byte[] body;
            try (InputStream in = exchange.getRequestBody()) {
                body = in.readAllBytes();
            }
            Map<String, String> headers = new LinkedHashMap<>();
            exchange.getRequestHeaders().forEach((k, v) -> headers.put(k, String.join(",", v)));
            Canned next;
            synchronized (this) {
                seen.add(new Recorded(exchange.getRequestMethod(), exchange.getRequestURI().getRawPath(), headers, body));
                next = script.poll();
            }
            if (next == null) {
                next = Canned.json(599, "{\"error\":{\"code\":\"SCRIPT_EMPTY\",\"message\":\"no more answers\"}}");
            }
            next.headers.forEach((k, v) -> exchange.getResponseHeaders().add(k, v));
            exchange.sendResponseHeaders(next.status, next.body.length == 0 ? -1 : next.body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(next.body);
            }
        });
        server.start();
    }

    String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    synchronized List<Recorded> requests() {
        return new ArrayList<>(seen);
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
