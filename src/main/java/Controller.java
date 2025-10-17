import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class Controller {

    public Controller(int port, String bindAddr) {
        this.port = port;
        this.bindAddr = bindAddr;
    }

    private final int port;
    private final String bindAddr;

    public void start() throws IOException {
        InetSocketAddress addr = new InetSocketAddress(InetAddress.getByName(bindAddr), port);
        HttpServer server = HttpServer.create(addr, 0);

        server.createContext("/result", this::handleResult);

        server.createContext("/action/multiply", this::handleActionMultiple);

        server.start();
        System.out.println("WebServer: http://" + bindAddr + ":" + port + "/");
    }
//    private void handleAlarmTrigger(com.sun.net.httpserver.HttpExchange ex) throws IOException {
//        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendText(ex, 405, "Method Not Allowed"); return; }
//        TestClass name1 = new TestClass("Name1");
//        Gson gson = new Gson();
//        String json = gson.toJson(name1);
//        byte[] data = json.getBytes(java.nio.charset.StandardCharsets.UTF_8);
//        ex.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
//        ex.sendResponseHeaders(200, data.length);
//        try (java.io.OutputStream os = ex.getResponseBody()) { os.write(data); }
//    }

    private void handleResult(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendText(ex, 405, "Method Not Allowed");
            return;
        }
        ResultDto name1 = new ResultDto(0);
        Gson gson = new Gson();
        String body = gson.toJson(name1);
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(200, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }

    private void handleActionMultiple(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { sendText(ex, 405, "Method Not Allowed"); return; }
        InputStream inputStream = ex.getRequestBody();
        String result =  new BufferedReader(new InputStreamReader(inputStream))
                .lines().parallel().collect(Collectors.joining("\n"));

        System.out.printf(result);

        String body = "ok";
        byte[] data = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(200, data.length);
        try (java.io.OutputStream os = ex.getResponseBody()) { os.write(data); }
    }



    // -------------------- Helpers --------------------
    private static void sendText(HttpExchange ex, int code, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }

}



