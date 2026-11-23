
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RestApiServer {

    private final CentralController controller;
    private final SystemConfig config;
    private HttpServer server;

    // constructor
    public RestApiServer(SystemConfig config, CentralController controller) {
        this.config = config;
        this.controller = controller;
    }

    public void start() throws IOException {
        //creation of server with the selected port 
        server = HttpServer.create(new InetSocketAddress(config.getPort()), 0);

        //2 endpoints that call UI
        server.createContext("/api/requests", this::handleFloorRequest);
        server.createContext("/api/elevators", this::handleGetElevators);

        server.setExecutor(null);
        server.start();
        System.out.println("Ο REST server τρέχει στο http://localhost:" + config.getPort());
    }

    //first endpoint POST /api/requests (passenger request)
    private void handleFloorRequest(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\":\"Only POST is allowed\"}");
            return;
        }

        //JSON
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        System.out.println("Νέο αίτημα!:" + body);

        try {
            int fromFloor = extractInt(body, "fromFloor");
            int toFloor = extractInt(body, "toFloor");

            //checking if floors are valid with isValidFloor() method from SystemConfig
            if (!config.isValidFloor(fromFloor) || !config.isValidFloor(toFloor) || fromFloor == toFloor) {
                sendResponse(exchange, 400, "{\"error\": \"Invalid floor\"}");
                return;
            }

            controller.handleRequest(fromFloor, toFloor);
            String chosenElevator = controller.handleRequest(fromFloor, toFloor);
            /// 
            String jsonResponse = "{\"elevatorId\":\"" + chosenElevator + "\"}";
            sendResponse(exchange, 200, jsonResponse);

        } catch (Exception e) {
            sendResponse(exchange, 400, "{\"error\":\"Bad JSON format\"}");

        }
    }

    //second endpoint GET/api/elevators
    private void handleGetElevators(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\": \"Only GET is allowed\"}");
            return;
        }

        ArrayList<ElevatorInfo> elevators = controller.getAllElevators();
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < elevators.size(); i++) {
            ElevatorInfo e = elevators.get(i);
            json.append("{\"id\":\"").append(e.getId())
                    .append("\",\"floor\":").append(e.getCurrentf())
                    .append(",\"direction\":\"").append(e.getDirect())
                    .append("\",\"doorState\":\"CLOSED\"}");

            if (i < elevators.size() - 1) {
                json.append(",");

            }

        }
        json.append("]");
        sendResponse(exchange, 200, json.toString());

    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);

        }
    }

    private int extractInt(String json, String key) {
        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        int colonIndex = json.indexOf(":", keyIndex);
        int endIndex = json.indexOf(",", colonIndex);
        if (endIndex == -1) {
            endIndex = json.indexOf("}", colonIndex);

        }
        String value = json.substring(colonIndex + 1, endIndex).trim();
        return Integer.parseInt(value);

    }
}
