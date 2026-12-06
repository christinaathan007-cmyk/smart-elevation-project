
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.Executors;

public class RestApiServer {

    private final CentralController controller;
    private final SystemConfig config;
    private HttpServer server;
    private final ArrayList<ElevatorCommand> pendingCommands = new ArrayList<>();

    // constructor
    public RestApiServer(SystemConfig config, CentralController controller) {
        this.config = config;
        this.controller = controller;
    }

    public void start() throws IOException {
        //creation of server with the selected port 
        server = HttpServer.create(new InetSocketAddress(config.getPort()), 0);

        //important endpoints 
        server.createContext("/api/requests", this::handleFloorRequest);
        server.createContext("/api/elevators", this::handleGetElevators);
        server.createContext("/api/elevators/status", this::handleStatusUpdate);
        server.createContext("/api/commands", this::handleGetCommands);

        //using ready class Executors by java so we can handle many requests
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("Ο REST server τρέχει στο http://localhost:" + config.getPort());
    }

    //first endpoint POST /api/requests (passenger request)
    private void handleFloorRequest(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"ΣΦΑΛΜΑ\":\"Μόνο το POST επιτρέπεται\"}");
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
                sendResponse(exchange, 400, "{\"ΣΦΑΛΜΑ\": \"Λάθος δεδομένα ανελκυστήρα\"}");
                return;
            }

            String chosenElevator = controller.handleRequest(fromFloor, toFloor);
            //in case the chosen elevator is unavailable 
            if (chosenElevator == null) {
                sendResponse(exchange, 503, "{\"ΣΦΑΛΜΑ\":\"Μη διαθέσιμος ανελκυστήρας ή άκυροι ορόφοι\"}");
                return;
            }

            synchronized (pendingCommands) {
                pendingCommands.add(new ElevatorCommand(chosenElevator, fromFloor, "ADD_STOP"));
                pendingCommands.add(new ElevatorCommand(chosenElevator, toFloor, "ADD_STOP"));
            }
            String jsonResponse = "{\"elevatorId\":\"" + chosenElevator + "\"}";
            sendResponse(exchange, 200, jsonResponse);

        } catch (Exception e) {
            sendResponse(exchange, 400, "{\"ΣΦΑΛΜΑ\":\"Μη έγκυρη μορφή JSON\"}");

        }
    }

    //second endpoint GET/api/elevators
    private void handleGetElevators(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"ΣΦΑΛΜΑ\": \"Επιτρέπεται μόνο το GET\"}");
            return;
        }

        ArrayList<ElevatorInfo> elevators = controller.getAllElevators();
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < elevators.size(); i++) {
            ElevatorInfo e = elevators.get(i);
            json.append("{\"id\":\"").append(e.getId())
                    .append("\",\"floor\":").append(e.getCurrentf())
                    .append(",\"direction\":\"").append(e.getDirect())
                    .append("\",\"status\":\"").append(e.getOpstatus())
                    .append("\",\"weight\":").append(e.getCurrentWeight());

            if (i < elevators.size() - 1) {
                json.append(",");

            }
        }

        json.append("]");
        sendResponse(exchange, 200, json.toString());

    }
    //third endpoint POST/api/elevators

    private void handleStatusUpdate(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"ΣΦΑΛΜΑ\": \"Επιτρέπεται μόνο το POST\"}");
            return;
        }

        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        System.out.println("Νέα Ενημέρωση Κατάστασης!:" + body);

        try {
            String elevatorId = extractString(body, "elevatorId");
            String dirStr = extractString(body, "direction");
            String statusStr = extractString(body, "status");
            int currentFloor = extractInt(body, "currentFloor");
            double weight = extractDouble(body, "weight");

            if (elevatorId == null || dirStr == null || statusStr == null || !config.isValidFloor(currentFloor) || Double.isNaN(weight) || weight < 0) {
                sendResponse(exchange, 400, "{\"ΣΦΑΛΜΑ\":\"Λάθος ή ελλιπή δεδομένα \"}");
                return;
            }

            //turning Strings into enums
            Direction direction = Direction.valueOf(dirStr.toUpperCase());
            ElevatorState status = ElevatorState.valueOf(statusStr.toUpperCase());

            ElevatorCommand safetyCmd = controller.updateElevatorStatus(elevatorId, currentFloor, direction, status, weight);
            if (safetyCmd != null) {
                synchronized (pendingCommands) {
                    pendingCommands.add(safetyCmd);

                }
            }

            sendResponse(exchange, 200, "{\"status\":\"updated\"}");

        } catch (Exception e) {
            sendResponse(exchange, 400, "{\"ΣΦΑΛΜΑ\": \"Μη έγκυρη μορφή JSON\"}");
        }
    }

    private void handleGetCommands(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"ΣΦΑΛΜΑ\":\"Επιτρέπεται μόνο το GET\"}");
            return;
        }
        ArrayList<ElevatorCommand> commands;
        synchronized (pendingCommands) {
            commands = new ArrayList<>(pendingCommands);
            pendingCommands.clear();
        }
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < commands.size(); i++) {
            ElevatorCommand cmd = commands.get(i);
            json.append("{")
                    .append("\"elevatorId\":\"").append(cmd.getIdEl()).append("\",")
                    .append("\"targetFloor\":").append(cmd.getTargetFloor()).append(",")
                    .append("\"instruction\":\"").append(cmd.getInstruction()).append("\"")
                    .append("}");
            if (i < commands.size() - 1) {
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

    private String extractString(String json, String key) {
        if (json == null) {
            return null;
        }

        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        if (keyIndex < 0) {
            return null;
        }

        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex < 0) {
            return null;
        }
        int startQuote = json.indexOf("\"", colonIndex + 1);
        if (startQuote < 0) {
            return null;
        }
        int endQuote = json.indexOf("\"", startQuote + 1);
        if (endQuote < 0) {
            return null;
        }
        return json.substring(startQuote + 1, endQuote);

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

    private double extractDouble(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) {
            return Double.NaN;
        }

        int colonIndex = json.indexOf(":", keyIndex + searchKey.length());
        if (colonIndex == -1) {
            return Double.NaN;
        }

        int start = colonIndex + 1;
        while (start < json.length()
                && Character.isWhitespace(json.charAt(start))) {
            start++;

        }
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.')) {
            end++;

        }

        if (start == end) {
            return Double.NaN;
        }
        try {
            return Double.parseDouble(json.substring(start, end));

        } catch (NumberFormatException e) {
            return Double.NaN;

        }

    }

}
