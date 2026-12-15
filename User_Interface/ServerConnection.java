package User_Interface;

import common.FloorRequest;
import common.FloorResponse;
import common.ElevatorStatus;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ServerConnection {
    private String requestsUrl = "http://localhost:8080/api/requests";
    private String elevatorsUrl = "http://localhost:8080/api/elevators";
    
    public FloorResponse callElevator(FloorRequest request) throws Exception {
        URL url = URI.create(requestsUrl).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        String json = "{\"fromFloor\": " + request.getFromFloor() + ", \"toFloor\": " + request.getToFloor() + "}";
        OutputStream os = conn.getOutputStream();
        os.write(json.getBytes());
        os.close();
        int responseCode = conn.getResponseCode();
        if (responseCode == 503) {
            throw new Exception("Δεν υπάρχει διαθέσιμος ανελκυστήρας (Υπερφόρτωση ή Εκτός Λειτουργίας).");
        }

        Scanner scanner = new Scanner(conn.getInputStream());
        String response = "";
        while (scanner.hasNextLine()) {
            response += scanner.nextLine();
        }
        scanner.close();

        response = response.replace("{", "").replace("}", "").replace("\"","");
        String id = response.split(":")[1].trim();

        FloorResponse floorResponse = new FloorResponse();
        floorResponse.setSelectedElevator(id);
        floorResponse.setStatus("OK");
        return floorResponse;

    }
        public List<ElevatorStatus> viewStatus() throws Exception {
        URL url = URI.create(elevatorsUrl).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        Scanner scanner = new Scanner (conn.getInputStream());
        String response = "";
        while (scanner.hasNextLine()) {
            response  += scanner.nextLine();
        }
        scanner.close();

        List<ElevatorStatus> list = new ArrayList<>();
        response = response.replace("[", "").replace("]", "").replace("\"", "").trim();
        
        if (response.isEmpty()) {
            return list;
        }
        
        String[] items = response.split("\\},\s*\\{");
        for (int i=0; i < items.length; i++) {
            String item = items[i].replace("{", "").replace("}", "");
            String[] parts = item.split(",");

            String id = parts[0].split(":")[1].trim();
            int floor = Integer.parseInt(parts[1].split(":")[1].trim());
            String direction = parts[2].split(":")[1].trim();
            String elevatorStatus = parts[3].split(":")[1].trim();
            double weight = Double.parseDouble(parts[4].split(":")[1].trim());

            ElevatorStatus status = new ElevatorStatus();
            status.setElevatorId(id);
            status.setCurrentFloor(floor);
            status.setDirection(direction);
            status.setStatus(elevatorStatus);
            status.setCurrentWeight(weight);

            list.add(status);
        }

        return list;
    }
 }
