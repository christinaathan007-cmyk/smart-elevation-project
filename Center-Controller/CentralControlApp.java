
public class CentralControlApp {

    public static void main(String[] args) {
        //user has to give the number of elevators, number of floor, and port number as command line arguments
        if (args.length < 3) {
            System.out.println("Παρακαλώ εισάγετε 3 ορίσματα! ");
            System.exit(1);

        }

        try {
            //parsing arguments to integers
            int numElevators = Integer.parseInt(args[0]);
            int numFloors = Integer.parseInt(args[1]);
            int port = Integer.parseInt(args[2]);

            //Creation of the SystemConfig object with given parameters
            SystemConfig config = new SystemConfig(numElevators, numFloors, port);

            System.out.println("Το σύστημα ρυθμίστηκε με επιτυχία! ");
            System.out.println(config);
            CentralController controller = new CentralController(config);
            RestApiServer server = new RestApiServer(config, controller);
            server.start();
            //catching exceptions
        } catch (NumberFormatException e) {
            System.out.println("ΣΦΑΛΜΑ΄: όλα τα ορίσματα πρέπει να είναι ακέραιοι! ");
        } catch (IllegalArgumentException e) {
            System.out.println(" ΣΦΑΛΜΑ! " + " " + e.getMessage());
        } catch (Exception e) {
            System.out.println("ΣΦΑΛΜΑ ΣΤΟΝ SERVER:" + e.getMessage());
        }
    }
}
