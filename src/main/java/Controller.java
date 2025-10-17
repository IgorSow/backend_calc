import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class Controller {

    private final int port;
    private final String bindAddr;

    public Controller(int port, String bindAddr) {
        this.port = port;
        this.bindAddr = bindAddr;
    }

    public void start() throws IOException {
        InetSocketAddress addr = new InetSocketAddress(InetAddress.getByName(bindAddr), port);
        HttpServer server = HttpServer.create(addr, 0);

        server.createContext("/result", this::handleResult);
        server.createContext("/action/multiply", this::handleActionMultiple);

        server.start();
        System.out.println("WebServer: http://" + bindAddr + ":" + port + "/");
    }

    // -------------------- ENDPOINTS --------------------

    private void handleResult(HttpExchange ex) throws IOException {
        addCorsHeaders(ex); // 🔹 dodaj CORS nagłówki

        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            sendEmptyResponse(ex);
            return;
        }

        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendText(ex, 405, "Method Not Allowed");
            return;
        }

        ResultDto resultDto = new ResultDto(0);
        Gson gson = new Gson();
        String body = gson.toJson(resultDto);

        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(200, data.length);

        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    private void handleActionMultiple(HttpExchange ex) throws IOException {
        addCorsHeaders(ex); // 🔹 dodaj CORS nagłówki

        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            sendEmptyResponse(ex);
            return;
        }

        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendText(ex, 405, "Method Not Allowed");
            return;
        }

        InputStream inputStream = ex.getRequestBody();
        String body = new BufferedReader(new InputStreamReader(inputStream))
                .lines().collect(Collectors.joining("\n"));

        ObjectMapper mapper = new ObjectMapper();

        try {
            ActionDto actionDto = mapper.readValue(body, ActionDto.class);
            int resultMultiply = actionDto.firstValue * actionDto.secondValue;

            ResultDto resultDto = new ResultDto(resultMultiply);
            String jsonResponse = mapper.writeValueAsString(resultDto);
            byte[] data = jsonResponse.getBytes(StandardCharsets.UTF_8);

            ex.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            ex.sendResponseHeaders(200, data.length);

            try (OutputStream os = ex.getResponseBody()) {
                os.write(data);
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendText(ex, 500, "Internal Server Error");
        }
    }

    // -------------------- HELPERS --------------------

    private static void addCorsHeaders(HttpExchange ex) {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "http://localhost:4200"); // ✅ tylko Angular
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static void sendEmptyResponse(HttpExchange ex) throws IOException {
        ex.sendResponseHeaders(204, -1); // No Content (CORS preflight)
        ex.close();
    }

    private static void sendText(HttpExchange ex, int code, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }
}
