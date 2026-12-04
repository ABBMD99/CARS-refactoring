package com.abbmd99.cars.api.http;

import com.abbmd99.cars.api.service.AccidentReportService;
import com.abbmd99.cars.api.store.InMemoryStores;
import com.abbmd99.cars.api.validation.AccidentRequestValidator;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiServerTest {

    private final InMemoryStores.Accidents accidents = new InMemoryStores.Accidents();
    private final HttpClient http = HttpClient.newHttpClient();
    private ApiServer server;

    @BeforeEach
    void start() throws IOException {
        InMemoryStores.Hospitals hospitals = new InMemoryStores.Hospitals()
                .with(new Hospital(3, 0, 100, HospitalName.HOSPITAL3, List.of()));
        AccidentReportService service = new AccidentReportService(accidents, hospitals,
                new AccidentRequestValidator(), Clock.systemUTC());
        server = new ApiServer(new InetSocketAddress("127.0.0.1", 0), service);
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(uri(path)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String json) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(uri(path))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + server.port() + path);
    }

    private static String idIn(String json) {
        Matcher matcher = Pattern.compile("\"id\":\"([0-9a-f]{24})\"").matcher(json);
        assertTrue(matcher.find(), json);
        return matcher.group(1);
    }

    @Test
    void healthAnswersOk() throws Exception {
        HttpResponse<String> response = get("/health");

        assertEquals(200, response.statusCode());
        assertEquals("{\"status\":\"ok\"}", response.body());
        assertEquals("application/json; charset=utf-8", response.headers().firstValue("Content-Type").orElseThrow());
    }

    @Test
    void validReportIsCreated() throws Exception {
        HttpResponse<String> response = post("/accidents",
                "{\"patientName\":\"Amina\",\"severity\":2,\"sex\":\"FEMALE\",\"injuries\":[\"HEAD\"],\"description\":\"Car crash\"}");

        assertEquals(201, response.statusCode());
        String id = idIn(response.body());
        assertEquals("/accidents/" + id, response.headers().firstValue("Location").orElseThrow());
        assertTrue(response.body().contains("\"requestedHospital\":\"HOSPITAL3\""));
    }

    @ParameterizedTest(name = "severity {0} -> 422")
    @ValueSource(ints = {-1, 4})
    void severityOutOfRangeIs422(int severity) throws Exception {
        HttpResponse<String> response = post("/accidents", "{\"patientName\":\"Amina\",\"severity\":" + severity + "}");

        assertEquals(422, response.statusCode());
        assertEquals("{\"errors\":[\"severity: must be between 0 and 3\"]}", response.body());
    }

    @Test
    void wrongTypeIs422() throws Exception {
        HttpResponse<String> response = post("/accidents", "{\"patientName\":\"Amina\",\"severity\":\"high\"}");

        assertEquals(422, response.statusCode());
        assertEquals("{\"errors\":[\"severity: wrong type\"]}", response.body());
    }

    @Test
    void malformedJsonIs400() throws Exception {
        assertEquals(400, post("/accidents", "{\"patientName\": ").statusCode());
    }

    @Test
    void emptyBodyIs422() throws Exception {
        assertEquals(422, post("/accidents", "").statusCode());
    }

    @Test
    void statusFollowsTheReportUntilItIsRouted() throws Exception {
        String id = idIn(post("/accidents", "{\"patientName\":\"Amina\",\"severity\":1}").body());

        HttpResponse<String> before = get("/accidents/" + id);
        accidents.markProcessed(id, HospitalName.HOSPITAL3);
        HttpResponse<String> after = get("/accidents/" + id);

        assertEquals(200, before.statusCode());
        assertTrue(before.body().contains("\"processed\":false,\"assignedHospital\":null"), before.body());
        assertTrue(after.body().contains("\"processed\":true,\"assignedHospital\":\"HOSPITAL3\""), after.body());
    }

    @Test
    void unknownAccidentIs404() throws Exception {
        assertEquals(404, get("/accidents/0123456789abcdef01234567").statusCode());
    }

    @Test
    void hospitalPatientsAreListed() throws Exception {
        HttpResponse<String> response = get("/hospitals/HOSPITAL3/patients");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("{\"hospital\":\"HOSPITAL3\",\"numPatients\":0"), response.body());
        assertEquals(404, get("/hospitals/HOSPITAL9/patients").statusCode());
    }

    @Test
    void wrongMethodIs405WithAllowHeader() throws Exception {
        HttpResponse<String> response = get("/accidents");

        assertEquals(405, response.statusCode());
        assertEquals("POST", response.headers().firstValue("Allow").orElseThrow());
    }

    @Test
    void unknownPathIs404() throws Exception {
        assertEquals(404, get("/nothing-here").statusCode());
    }
}
