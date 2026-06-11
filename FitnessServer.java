import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class FitnessServer {

    public static void main(String[] args) throws Exception {
        // Create a server listening on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // Link the /api/saveWalk endpoint to our handler
        server.createContext("/api/saveWalk", new SaveWalkHandler());
	server.createContext("/api/auth", new AuthHandler());
        server.setExecutor(null); 
        server.start();
        
        System.out.println("Backend Server is running on http://localhost:8080/");
        System.out.println("Waiting for walk data from the frontend...");
    }

    static class SaveWalkHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 1. Handle CORS (Cross-Origin Resource Sharing) 
            // This tells the browser it's okay for your HTML file to send data here
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            // Handle preflight requests made by browsers
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            // 2. Process the actual POST request containing the data
            if ("POST".equals(exchange.getRequestMethod())) {
                InputStream is = exchange.getRequestBody();
                String jsonBody = new String(is.readAllBytes());
                
                try {
                   // Extract the new userId along with the rest of the data
                    int userId = (int) Double.parseDouble(extractValue(jsonBody, "\"userId\":").replace("\"", ""));
                    double distance = Double.parseDouble(extractValue(jsonBody, "\"distance\":"));
                    int steps = (int) Double.parseDouble(extractValue(jsonBody, "\"steps\":"));
                    int calories = (int) Double.parseDouble(extractValue(jsonBody, "\"calories\":"));
                    String time = extractStringValue(jsonBody, "\"time\":");

                    // Pass the userId into the Model
                    WalkSession session = new WalkSession(userId, distance, steps, calories, time);
                    
                    WalkDAO dao = new WalkDAO();
                    boolean success = dao.saveWalk(session);

                    if(success) {
                        System.out.println("Saved walk for User ID " + userId + "! Distance: " + distance + "km");
                    } else {
                        System.out.println("Failed to save to database.");
                    }

                    // Send success response back to the JavaScript
                    String response = "{\"success\":" + success + "}";
                    exchange.sendResponseHeaders(200, response.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    String errorResp = "{\"error\":\"Server Error\"}";
                    exchange.sendResponseHeaders(500, errorResp.getBytes().length);
                    exchange.getResponseBody().write(errorResp.getBytes());
                    exchange.getResponseBody().close();
                }
            }
        }

        // Helper methods to extract JSON values manually so we don't need Gson/Jackson jars
        private String extractValue(String json, String key) {
            int start = json.indexOf(key) + key.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end).trim();
        }

        private String extractStringValue(String json, String key) {
            int start = json.indexOf(key) + key.length();
            int quote1 = json.indexOf("\"", start);
            int quote2 = json.indexOf("\"", quote1 + 1);
            return json.substring(quote1 + 1, quote2);
        }
    }

static class AuthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())) {
                InputStream is = exchange.getRequestBody();
                String jsonBody = new String(is.readAllBytes());
                
                try {
                    // Extract data manually
                    String action = extractStringValue(jsonBody, "\"action\":");
                    String username = extractStringValue(jsonBody, "\"username\":");
                    String password = extractStringValue(jsonBody, "\"password\":");
                    
                    UserDAO dao = new UserDAO();
                    String response = "";

                    if ("login".equals(action)) {
                        int userId = dao.login(username, password);
                        if (userId != -1) {
                            response = "{\"success\":true, \"userId\":" + userId + "}";
                            System.out.println("User " + username + " logged in!");
                        } else {
                            response = "{\"success\":false, \"message\":\"Invalid credentials\"}";
                        }
                    } else if ("register".equals(action)) {
                        boolean success = dao.register(username, password);
                        if (success) {
                            response = "{\"success\":true}";
                            System.out.println("New user registered: " + username);
                        } else {
                            response = "{\"success\":false, \"message\":\"Username taken\"}";
                        }
                    }

                    exchange.sendResponseHeaders(200, response.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    String errorResp = "{\"success\":false}";
                    exchange.sendResponseHeaders(500, errorResp.getBytes().length);
                    exchange.getResponseBody().write(errorResp.getBytes());
                    exchange.getResponseBody().close();
                }
            }
        }
        
        // Helper to extract JSON strings
        private String extractStringValue(String json, String key) {
            int start = json.indexOf(key) + key.length();
            int quote1 = json.indexOf("\"", start);
            int quote2 = json.indexOf("\"", quote1 + 1);
            return json.substring(quote1 + 1, quote2);
        }
    }
	
}