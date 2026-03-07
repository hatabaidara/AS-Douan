import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Minimal web server for AS Douan.
 * - Serves static files from ./web
 * - Exposes REST-like API under /api
 */
public class WebServer {

    private final int port;
    private final Path webRoot;
    private final MemberDAO memberDAO;
    private final PaymentDAO paymentDAO;

    public WebServer(int port, Path webRoot) {
        this.port = port;
        this.webRoot = webRoot;
        this.memberDAO = new MemberDAO();
        this.paymentDAO = new PaymentDAO();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/health", this::handleHealth);
        server.createContext("/api/members", this::handleMembers);
        server.createContext("/api/payments", this::handlePayments);
        server.createContext("/", this::handleStatic);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("Web UI: http://localhost:" + port);
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }
        sendJson(exchange, 200, "{\"ok\":true}");
    }

    private void handleMembers(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String suffix = path.length() > "/api/members".length() ? path.substring("/api/members".length()) : "";

        try {
            if (suffix.isEmpty() || "/".equals(suffix)) {
                if ("GET".equals(method)) {
                    String query = exchange.getRequestURI().getQuery();
                    String q = getQueryParam(query, "q");
                    List<Member> members = (q == null || q.trim().isEmpty())
                        ? memberDAO.getAllMembers()
                        : memberDAO.searchMembers(q.trim());
                    sendJson(exchange, 200, membersToJson(members));
                    return;
                }
                if ("POST".equals(method)) {
                    Map<String, String> data = parseFormBody(exchange);
                    Member m = new Member();
                    String licence = valueOrDefault(data.get("licenceNumber"), memberDAO.generateLicenceNumber());
                    m.setLicenceNumber(licence);
                    m.setNom(required(data, "nom"));
                    m.setPrenom(required(data, "prenom"));
                    m.setTelephone(valueOrDefault(data.get("telephone"), ""));
                    m.setMensualite(parseDouble(data.get("mensualite"), "mensualite"));
                    m.setPhoto(valueOrDefault(data.get("photo"), ""));
                    m.setDateInscription(valueOrDefault(data.get("dateInscription"), LocalDate.now().toString()));

                    boolean ok = memberDAO.addMember(m);
                    if (!ok) {
                        sendDaoError(exchange, memberDAO.getLastError(), "Failed to add member");
                        return;
                    }
                    sendJson(exchange, 201, "{\"ok\":true}");
                    return;
                }

                methodNotAllowed(exchange);
                return;
            }

            int id = parsePathId(suffix);
            if ("PUT".equals(method)) {
                Map<String, String> data = parseFormBody(exchange);
                Member m = new Member();
                m.setId(id);
                m.setNom(required(data, "nom"));
                m.setPrenom(required(data, "prenom"));
                m.setTelephone(valueOrDefault(data.get("telephone"), ""));
                m.setMensualite(parseDouble(data.get("mensualite"), "mensualite"));
                m.setPhoto(valueOrDefault(data.get("photo"), ""));
                m.setDateInscription(valueOrDefault(data.get("dateInscription"), LocalDate.now().toString()));

                boolean ok = memberDAO.updateMember(m);
                if (!ok) {
                    sendDaoError(exchange, memberDAO.getLastError(), "Failed to update member");
                    return;
                }
                sendJson(exchange, 200, "{\"ok\":true}");
                return;
            }

            if ("DELETE".equals(method)) {
                boolean ok = memberDAO.deleteMember(id);
                if (!ok) {
                    sendDaoError(exchange, memberDAO.getLastError(), "Failed to delete member");
                    return;
                }
                sendJson(exchange, 200, "{\"ok\":true}");
                return;
            }

            methodNotAllowed(exchange);
        } catch (BadRequestException e) {
            sendJson(exchange, 400, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private void handlePayments(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String suffix = path.length() > "/api/payments".length() ? path.substring("/api/payments".length()) : "";

        try {
            if (suffix.isEmpty() || "/".equals(suffix)) {
                if ("GET".equals(method)) {
                    String query = exchange.getRequestURI().getQuery();
                    String q = getQueryParam(query, "q");
                    List<Payment> payments = (q == null || q.trim().isEmpty())
                        ? paymentDAO.getAllPayments()
                        : paymentDAO.searchPayments(q.trim());
                    sendJson(exchange, 200, paymentsToJson(payments));
                    return;
                }

                if ("POST".equals(method)) {
                    Map<String, String> data = parseFormBody(exchange);
                    Payment p = new Payment();
                    p.setMemberId(parseInt(data.get("memberId"), "memberId"));
                    p.setAmount(parseDouble(data.get("amount"), "amount"));
                    p.setStatus(required(data, "status"));
                    p.setMode(valueOrDefault(data.get("mode"), ""));
                    p.setMonth(required(data, "month"));
                    p.setDate(valueOrDefault(data.get("date"), LocalDate.now().toString()));

                    boolean ok = paymentDAO.addPayment(p);
                    if (!ok) {
                        sendDaoError(exchange, paymentDAO.getLastError(), "Failed to add payment");
                        return;
                    }
                    sendJson(exchange, 201, "{\"ok\":true}");
                    return;
                }

                methodNotAllowed(exchange);
                return;
            }

            int id = parsePathId(suffix);
            if ("PUT".equals(method)) {
                Map<String, String> data = parseFormBody(exchange);
                Payment p = new Payment();
                p.setId(id);
                p.setMemberId(parseInt(data.get("memberId"), "memberId"));
                p.setAmount(parseDouble(data.get("amount"), "amount"));
                p.setStatus(required(data, "status"));
                p.setMode(valueOrDefault(data.get("mode"), ""));
                p.setMonth(required(data, "month"));
                p.setDate(valueOrDefault(data.get("date"), LocalDate.now().toString()));

                boolean ok = paymentDAO.updatePayment(p);
                if (!ok) {
                    sendDaoError(exchange, paymentDAO.getLastError(), "Failed to update payment");
                    return;
                }
                sendJson(exchange, 200, "{\"ok\":true}");
                return;
            }

            if ("DELETE".equals(method)) {
                boolean ok = paymentDAO.deletePayment(id);
                if (!ok) {
                    sendDaoError(exchange, paymentDAO.getLastError(), "Failed to delete payment");
                    return;
                }
                sendJson(exchange, 200, "{\"ok\":true}");
                return;
            }

            methodNotAllowed(exchange);
        } catch (BadRequestException e) {
            sendJson(exchange, 400, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            methodNotAllowed(exchange);
            return;
        }

        String rawPath = exchange.getRequestURI().getPath();
        String relative = rawPath.equals("/") ? "index.html" : rawPath.substring(1);

        Path target = webRoot.resolve(relative).normalize();
        if (!target.startsWith(webRoot) || !Files.exists(target) || Files.isDirectory(target)) {
            sendJson(exchange, 404, "{\"error\":\"Not found\"}");
            return;
        }

        String mime = mimeType(target);
        byte[] content = Files.readAllBytes(target);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", mime);
        exchange.sendResponseHeaders(200, content.length);
        exchange.getResponseBody().write(content);
        exchange.close();
    }

    private static String mimeType(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".json")) return "application/json; charset=utf-8";
        return "application/octet-stream";
    }

    private static void methodNotAllowed(HttpExchange exchange) throws IOException {
        sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
    }

    private static void sendDaoError(HttpExchange exchange, String details, String fallback) throws IOException {
        String message = (details == null || details.isBlank()) ? fallback : details;
        sendJson(exchange, 500, "{\"error\":\"" + esc(message) + "\"}");
    }

    private static void sendJson(HttpExchange exchange, int status, String payload) throws IOException {
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "application/json; charset=utf-8");
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static Map<String, String> parseFormBody(HttpExchange exchange) throws IOException {
        String body = readBody(exchange.getRequestBody());
        return parseUrlEncoded(body);
    }

    private static String readBody(InputStream is) throws IOException {
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseUrlEncoded(String data) {
        Map<String, String> out = new HashMap<>();
        if (data == null || data.isEmpty()) {
            return out;
        }
        String[] pairs = data.split("&");
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int idx = pair.indexOf('=');
            String key = idx >= 0 ? pair.substring(0, idx) : pair;
            String value = idx >= 0 ? pair.substring(idx + 1) : "";
            String k = urlDecode(key);
            String v = urlDecode(value);
            out.put(k, v);
        }
        return out;
    }

    private static String getQueryParam(String query, String key) {
        if (query == null || query.isEmpty()) {
            return null;
        }
        Map<String, String> map = parseUrlEncoded(query);
        return map.get(key);
    }

    private static String urlDecode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static int parsePathId(String suffix) throws BadRequestException {
        String cleaned = suffix.startsWith("/") ? suffix.substring(1) : suffix;
        if (cleaned.endsWith("/")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }
        if (cleaned.isEmpty()) {
            throw new BadRequestException("Missing ID in path");
        }
        return parseInt(cleaned, "id");
    }

    private static String required(Map<String, String> data, String key) throws BadRequestException {
        String value = data.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException("Missing field: " + key);
        }
        return value.trim();
    }

    private static String valueOrDefault(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private static int parseInt(String value, String field) throws BadRequestException {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            throw new BadRequestException("Invalid integer for field: " + field);
        }
    }

    private static double parseDouble(String value, String field) throws BadRequestException {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            throw new BadRequestException("Invalid number for field: " + field);
        }
    }

    private static String membersToJson(List<Member> members) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            if (i > 0) sb.append(',');
            sb.append('{')
                .append("\"id\":").append(m.getId()).append(',')
                .append("\"licenceNumber\":\"").append(esc(m.getLicenceNumber())).append("\",")
                .append("\"nom\":\"").append(esc(m.getNom())).append("\",")
                .append("\"prenom\":\"").append(esc(m.getPrenom())).append("\",")
                .append("\"telephone\":\"").append(esc(m.getTelephone())).append("\",")
                .append("\"mensualite\":").append(m.getMensualite()).append(',')
                .append("\"photo\":\"").append(esc(m.getPhoto())).append("\",")
                .append("\"dateInscription\":\"").append(esc(m.getDateInscription())).append("\"")
                .append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    private static String paymentsToJson(List<Payment> payments) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < payments.size(); i++) {
            Payment p = payments.get(i);
            if (i > 0) sb.append(',');
            sb.append('{')
                .append("\"id\":").append(p.getId()).append(',')
                .append("\"memberId\":").append(p.getMemberId()).append(',')
                .append("\"amount\":").append(p.getAmount()).append(',')
                .append("\"status\":\"").append(esc(p.getStatus())).append("\",")
                .append("\"mode\":\"").append(esc(p.getMode())).append("\",")
                .append("\"month\":\"").append(esc(p.getMonth())).append("\",")
                .append("\"date\":\"").append(esc(p.getDate())).append("\"")
                .append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    private static String esc(String input) {
        if (input == null) {
            return "";
        }
        return input
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r");
    }

    private static class BadRequestException extends Exception {
        public BadRequestException(String message) {
            super(message);
        }
    }
}
