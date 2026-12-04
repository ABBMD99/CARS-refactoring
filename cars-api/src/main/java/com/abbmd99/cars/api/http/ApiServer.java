package com.abbmd99.cars.api.http;

import com.abbmd99.cars.api.dto.AccidentRequest;
import com.abbmd99.cars.api.dto.Responses;
import com.abbmd99.cars.api.service.AccidentReportService;
import com.abbmd99.cars.api.service.InvalidRequestException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ApiServer {

    private static final Logger LOG = System.getLogger(ApiServer.class.getName());
    private static final Pattern ACCIDENT = Pattern.compile("^/accidents/([^/]+)/?$");
    private static final Pattern PATIENTS = Pattern.compile("^/hospitals/([^/]+)/patients/?$");

    private final HttpServer server;
    private final ExecutorService executor;
    private final AccidentReportService service;
    private final ObjectMapper json = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ApiServer(InetSocketAddress address, AccidentReportService service) throws IOException {
        this.service = service;
        this.server = HttpServer.create(address, 0);
        this.executor = Executors.newFixedThreadPool(8);
        server.setExecutor(executor);
        server.createContext("/", this::handle);
    }

    public void start() {
        server.start();
        LOG.log(Level.INFO, "CARS API listening on port {0}", port());
    }

    public void stop() {
        server.stop(1);
        executor.shutdown();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    private void handle(HttpExchange exchange) {
        try {
            route(exchange);
        } catch (Exception unexpected) {
            LOG.log(Level.ERROR, "Unexpected error on " + exchange.getRequestURI(), unexpected);
            sendQuietly(exchange, 500, new Responses.Error(List.of("internal error")));
        } finally {
            exchange.close();
        }
    }

    private void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        Matcher accident = ACCIDENT.matcher(path);
        Matcher patients = PATIENTS.matcher(path);

        if (path.equals("/health")) {
            if (allowed(exchange, "GET")) {
                send(exchange, 200, new Responses.Health("ok"));
            }
        } else if (path.equals("/accidents") || path.equals("/accidents/")) {
            if (allowed(exchange, "POST")) {
                createAccident(exchange);
            }
        } else if (accident.matches()) {
            if (allowed(exchange, "GET")) {
                sendOr404(exchange, service.status(accident.group(1)), "accident not found");
            }
        } else if (patients.matches()) {
            if (allowed(exchange, "GET")) {
                sendOr404(exchange, service.patients(patients.group(1)), "hospital not found");
            }
        } else {
            send(exchange, 404, new Responses.Error(List.of("no route for " + method + " " + path)));
        }
    }

    private void createAccident(HttpExchange exchange) throws IOException {
        byte[] body = exchange.getRequestBody().readAllBytes();
        if (body.length == 0) {
            send(exchange, 422, new Responses.Error(List.of("body: a JSON object is required")));
            return;
        }
        AccidentRequest request;
        try {
            request = json.readValue(body, AccidentRequest.class);
        } catch (JsonParseException malformed) {
            send(exchange, 400, new Responses.Error(List.of("body: malformed JSON")));
            return;
        } catch (MismatchedInputException wrongType) {
            send(exchange, 422, new Responses.Error(List.of(fieldOf(wrongType) + ": wrong type")));
            return;
        } catch (JsonProcessingException unreadable) {
            send(exchange, 400, new Responses.Error(List.of("body: unreadable JSON")));
            return;
        }

        try {
            Responses.AccidentCreated created = service.submit(request);
            exchange.getResponseHeaders().add("Location", "/accidents/" + created.id());
            send(exchange, 201, created);
        } catch (InvalidRequestException invalid) {
            send(exchange, 422, new Responses.Error(invalid.errors()));
        }
    }

    private boolean allowed(HttpExchange exchange, String method) throws IOException {
        if (exchange.getRequestMethod().equalsIgnoreCase(method)) {
            return true;
        }
        exchange.getResponseHeaders().add("Allow", method);
        send(exchange, 405, new Responses.Error(List.of("method not allowed, use " + method)));
        return false;
    }

    private void sendOr404(HttpExchange exchange, java.util.Optional<?> body, String notFound) throws IOException {
        if (body.isPresent()) {
            send(exchange, 200, body.get());
        } else {
            send(exchange, 404, new Responses.Error(List.of(notFound)));
        }
    }

    private void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = json.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private void sendQuietly(HttpExchange exchange, int status, Object body) {
        try {
            send(exchange, status, body);
        } catch (IOException | IllegalStateException alreadySent) {
            LOG.log(Level.DEBUG, "Could not send the response to " + exchange.getRequestURI(), alreadySent);
        }
    }

    private static String fieldOf(JsonMappingException exception) {
        String field = exception.getPath().stream()
                .map(JsonMappingException.Reference::getFieldName)
                .filter(name -> name != null)
                .collect(Collectors.joining("."));
        return field.isEmpty() ? "body" : field;
    }
}
