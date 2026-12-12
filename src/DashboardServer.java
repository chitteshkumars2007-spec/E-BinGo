import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class DashboardServer {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8080;
    private static final int RECENT_RECORD_LIMIT = 10;
    private static final String[] CATEGORIES = {
        "Plastic", "Paper", "Metal", "E-Waste", "Other"
    };

    private final UserManager userManager;
    private final WasteManager wasteManager;
    private HttpServer server;

    public DashboardServer(UserManager userManager, WasteManager wasteManager) {
        this.userManager = userManager;
        this.wasteManager = wasteManager;
    }

    public void start() {
        if (server != null) {
            System.out.println("Dashboard server is already running at " + getDashboardUrl());
            return;
        }

        try {
            HttpServer newServer = HttpServer.create(
                    new InetSocketAddress(HOST, PORT), 0);
            newServer.createContext("/", this::handleRequest);
            newServer.start();
            server = newServer;

            System.out.println("Dashboard server started at " + getDashboardUrl());
            openDashboardInBrowser();
        } catch (IOException exception) {
            System.err.println("Could not start the dashboard server: " + exception.getMessage());
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            System.out.println("Dashboard server stopped.");
        }
    }

    private String getDashboardUrl() {
        return "http://" + HOST + ":" + PORT + "/";
    }

    private void openDashboardInBrowser() {
        try {
            if (!Desktop.isDesktopSupported()) {
                System.out.println("Open " + getDashboardUrl() + " in your browser.");
                return;
            }

            Desktop desktop = Desktop.getDesktop();
            if (!desktop.isSupported(Desktop.Action.BROWSE)) {
                System.out.println("Open " + getDashboardUrl() + " in your browser.");
                return;
            }

            Thread browserThread = new Thread(() -> {
                try {
                    desktop.browse(URI.create(getDashboardUrl()));
                } catch (IOException | UnsupportedOperationException | SecurityException exception) {
                    System.err.println("Could not open the dashboard browser: "
                            + exception.getMessage());
                }
            }, "ebingo-dashboard-browser");
            browserThread.setDaemon(true);
            browserThread.start();
        } catch (UnsupportedOperationException | SecurityException exception) {
            System.err.println("Could not open the dashboard browser: "
                    + exception.getMessage());
        }
    }

    private void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");
            sendText(exchange, 405, "Method not allowed.");
            return;
        }

        if ("/api/dashboard".equals(path)) {
            handleDashboardApi(exchange);
        } else if ("/".equals(path) || "/dashboard.html".equals(path)) {
            serveAsset(exchange, "dashboard.html", "text/html; charset=utf-8");
        } else if ("/dashboard.css".equals(path)) {
            serveAsset(exchange, "dashboard.css", "text/css; charset=utf-8");
        } else if ("/dashboard.js".equals(path)) {
            serveAsset(exchange, "dashboard.js", "text/javascript; charset=utf-8");
        } else {
            sendText(exchange, 404, "Not found.");
        }
    }

    private void handleDashboardApi(HttpExchange exchange) throws IOException {
        try {
            String json = buildDashboardJson();
            sendResponse(exchange, 200, "application/json; charset=utf-8",
                    json.getBytes(StandardCharsets.UTF_8));
        } catch (RuntimeException exception) {
            System.err.println("Could not build dashboard data: " + exception.getMessage());
            sendResponse(exchange, 500, "application/json; charset=utf-8",
                    createErrorJson("Could not build dashboard data.")
                            .getBytes(StandardCharsets.UTF_8));
        }
    }

    private String buildDashboardJson() {
        ArrayList<User> users = userManager.getUsers();
        ArrayList<WasteMaterial> materials = wasteManager.getWasteMaterials();
        ArrayList<CategorySummary> categorySummaries = new ArrayList<>();
        ArrayList<UserSummary> userSummaries = new ArrayList<>();

        for (String category : CATEGORIES) {
            categorySummaries.add(new CategorySummary(category));
        }
        for (User user : users) {
            userSummaries.add(new UserSummary(user));
        }

        double totalWasteWeight = 0;
        double totalEstimatedValue = 0;
        for (WasteMaterial material : materials) {
            double weight = material.getWeightInKilograms();
            double estimatedValue = wasteManager.calculateEstimatedValue(material);
            totalWasteWeight += weight;
            totalEstimatedValue += estimatedValue;

            CategorySummary categorySummary = findCategorySummary(
                    categorySummaries, material.getWasteCategory());
            if (categorySummary == null) {
                throw new IllegalStateException(
                        "Unknown waste category: " + material.getWasteCategory());
            }
            categorySummary.totalWeight += weight;
            categorySummary.estimatedValue += estimatedValue;

            UserSummary userSummary = findUserSummary(userSummaries, material.getUserId());
            if (userSummary == null) {
                throw new IllegalStateException(
                        "No registered user found with ID " + material.getUserId());
            }
            userSummary.materialCount++;
            userSummary.totalWeight += weight;
            userSummary.estimatedValue += estimatedValue;
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"totalUsers\":").append(users.size());
        json.append(",\"totalWasteMaterials\":").append(materials.size());
        json.append(",\"totalWasteWeight\":");
        appendJsonNumber(json, totalWasteWeight);
        json.append(",\"totalEstimatedValue\":");
        appendJsonNumber(json, totalEstimatedValue);

        json.append(",\"categories\":[");
        for (int i = 0; i < categorySummaries.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            CategorySummary summary = categorySummaries.get(i);
            json.append("{\"category\":");
            appendJsonString(json, summary.category);
            json.append(",\"weight\":");
            appendJsonNumber(json, summary.totalWeight);
            json.append(",\"estimatedValue\":");
            appendJsonNumber(json, summary.estimatedValue);
            json.append('}');
        }

        json.append("],\"users\":[");
        for (int i = 0; i < userSummaries.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            UserSummary summary = userSummaries.get(i);
            json.append("{\"userId\":").append(summary.userId);
            json.append(",\"userName\":");
            appendJsonString(json, summary.userName);
            json.append(",\"totalWasteMaterials\":").append(summary.materialCount);
            json.append(",\"totalWasteWeight\":");
            appendJsonNumber(json, summary.totalWeight);
            json.append(",\"totalEstimatedValue\":");
            appendJsonNumber(json, summary.estimatedValue);
            json.append('}');
        }

        json.append("],\"recentWasteRecords\":[");
        int firstRecentIndex = Math.max(0, materials.size() - RECENT_RECORD_LIMIT);
        boolean firstRecord = true;
        for (int i = materials.size() - 1; i >= firstRecentIndex; i--) {
            if (!firstRecord) {
                json.append(',');
            }
            firstRecord = false;

            WasteMaterial material = materials.get(i);
            double pricePerKg = wasteManager.getPricePerKgForCategory(
                    material.getWasteCategory());
            double estimatedValue = wasteManager.calculateEstimatedValue(material);
            UserSummary user = findUserSummary(userSummaries, material.getUserId());

            json.append("{\"userName\":");
            appendJsonString(json, user == null ? "Unknown user" : user.userName);
            json.append(",\"materialId\":").append(material.getMaterialId());
            json.append(",\"userId\":").append(material.getUserId());
            json.append(",\"materialName\":");
            appendJsonString(json, material.getMaterialName());
            json.append(",\"category\":");
            appendJsonString(json, material.getWasteCategory());
            json.append(",\"weight\":");
            appendJsonNumber(json, material.getWeightInKilograms());
            json.append(",\"pricePerKg\":");
            appendJsonNumber(json, pricePerKg);
            json.append(",\"estimatedValue\":");
            appendJsonNumber(json, estimatedValue);
            json.append('}');
        }

        return json.append("]}").toString();
    }

    private CategorySummary findCategorySummary(
            ArrayList<CategorySummary> summaries, String category) {
        for (CategorySummary summary : summaries) {
            if (summary.category.equals(category)) {
                return summary;
            }
        }
        return null;
    }

    private UserSummary findUserSummary(ArrayList<UserSummary> summaries, int userId) {
        for (UserSummary summary : summaries) {
            if (summary.userId == userId) {
                return summary;
            }
        }
        return null;
    }

    private void serveAsset(HttpExchange exchange, String fileName, String contentType)
            throws IOException {
        Path assetPath = Path.of(System.getProperty("user.dir"), fileName);
        if (!Files.isRegularFile(assetPath)) {
            sendText(exchange, 404, "Dashboard file not found: " + fileName);
            return;
        }

        byte[] content;
        try {
            content = Files.readAllBytes(assetPath);
        } catch (IOException exception) {
            System.err.println("Could not read dashboard file " + assetPath + ": "
                    + exception.getMessage());
            sendText(exchange, 500, "Could not read dashboard file.");
            return;
        }
        sendResponse(exchange, 200, contentType, content);
    }

    private void sendText(HttpExchange exchange, int statusCode, String message)
            throws IOException {
        sendResponse(exchange, statusCode, "text/plain; charset=utf-8",
                message.getBytes(StandardCharsets.UTF_8));
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String contentType,
                              byte[] responseBody) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(statusCode, responseBody.length);
        try (OutputStream response = exchange.getResponseBody()) {
            response.write(responseBody);
        }
    }

    private String createErrorJson(String message) {
        StringBuilder json = new StringBuilder("{\"error\":");
        appendJsonString(json, message);
        return json.append('}').toString();
    }

    private void appendJsonNumber(StringBuilder json, double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalStateException("Dashboard totals are outside the supported range.");
        }
        json.append(Double.toString(value));
    }

    private void appendJsonString(StringBuilder json, String value) {
        json.append('"');
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"':
                    json.append("\\\"");
                    break;
                case '\\':
                    json.append("\\\\");
                    break;
                case '\b':
                    json.append("\\b");
                    break;
                case '\f':
                    json.append("\\f");
                    break;
                case '\n':
                    json.append("\\n");
                    break;
                case '\r':
                    json.append("\\r");
                    break;
                case '\t':
                    json.append("\\t");
                    break;
                default:
                    if (character < 0x20) {
                        json.append(String.format("\\u%04x", (int) character));
                    } else {
                        json.append(character);
                    }
            }
        }
        json.append('"');
    }

    private static class CategorySummary {
        private final String category;
        private double totalWeight;
        private double estimatedValue;

        private CategorySummary(String category) {
            this.category = category;
        }
    }

    private static class UserSummary {
        private final int userId;
        private final String userName;
        private int materialCount;
        private double totalWeight;
        private double estimatedValue;

        private UserSummary(User user) {
            userId = user.getUserId();
            userName = user.getUserName();
        }
    }
}
