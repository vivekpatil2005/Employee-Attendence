package com.attendance.web;

import com.attendance.report.ReportGenerator;
import com.attendance.service.AttendanceService;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

public class WebServer {
    private static final Path WEB_ROOT = Paths.get("web").toAbsolutePath();

    public static void main(String[] args) throws Exception {
        AttendanceService svc = new AttendanceService();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", new StaticHandler());

        server.createContext("/api/employees", exchange -> {
            try {
                if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    var list = svc.listEmployees();
                    StringBuilder sb = new StringBuilder();
                    sb.append("[");
                    for (int i = 0; i < list.size(); i++) {
                        String s = list.get(i);
                        // s is "id: name (dept)"
                        String[] parts = s.split(":", 2);
                        String id = parts[0].trim();
                        String rest = parts[1].trim();
                        int idx = rest.lastIndexOf('(');
                        String name = rest.substring(0, idx).trim();
                        String dept = rest.substring(idx + 1, rest.length() - 1);
                        sb.append(String.format("{\"id\":%s,\"name\":\"%s\",\"department\":\"%s\"}", id, name, dept));
                        if (i < list.size() - 1) sb.append(",");
                    }
                    sb.append("]");
                    sendResponse(exchange, 200, sb.toString(), "application/json");
                } else if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String body = new String(exchange.getRequestBody().readAllBytes());
                    String name = parseJsonField(body, "name");
                    String dept = parseJsonField(body, "department");
                    int id = svc.addEmployee(name == null ? "" : name, dept == null ? "" : dept);
                    sendResponse(exchange, 201, "{\"id\":" + id + "}", "application/json");
                } else {
                    sendResponse(exchange, 405, "", "text/plain");
                }
            } catch (SQLException e) {
                sendResponse(exchange, 500, e.getMessage(), "text/plain");
            }
        });

        server.createContext("/api/checkin", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendResponse(exchange,405,"","text/plain"); return; }
            try {
                String body = new String(exchange.getRequestBody().readAllBytes());
                int id = Integer.parseInt(parseJsonField(body, "employeeId"));
                boolean ok = svc.checkIn(id);
                sendResponse(exchange, ok ? 200 : 400, "{\"ok\":" + ok + "}", "application/json");
            } catch (SQLException ex) {
                sendResponse(exchange,500,ex.getMessage(),"text/plain");
            }
        });

        server.createContext("/api/checkout", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendResponse(exchange,405,"","text/plain"); return; }
            try {
                String body = new String(exchange.getRequestBody().readAllBytes());
                int id = Integer.parseInt(parseJsonField(body, "employeeId"));
                boolean ok = svc.checkOut(id);
                sendResponse(exchange, ok ? 200 : 400, "{\"ok\":" + ok + "}", "application/json");
            } catch (SQLException ex) {
                sendResponse(exchange,500,ex.getMessage(),"text/plain");
            }
        });

        server.createContext("/api/report", exchange -> {
            try {
                URI uri = exchange.getRequestURI();
                String q = uri.getQuery();
                String start = null, end = null;
                if (q != null) {
                    for (String part : q.split("&")) {
                        if (part.startsWith("start=")) start = part.substring(6);
                        if (part.startsWith("end=")) end = part.substring(4);
                    }
                }
                if (start == null || end == null) { sendResponse(exchange,400,"Missing dates","text/plain"); return; }
                ReportGenerator rg = new ReportGenerator();
                Map<Integer, ReportGenerator.Summary> report = rg.generate(LocalDate.parse(start), LocalDate.parse(end));
                StringBuilder sb = new StringBuilder(); sb.append("[");
                int i = 0;
                for (var e : report.entrySet()) {
                    var s = e.getValue();
                    sb.append(String.format("{\"id\":%d,\"name\":\"%s\",\"department\":\"%s\",\"daysPresent\":%d}", e.getKey(), s.name, s.department, s.daysPresent));
                    if (++i < report.size()) sb.append(",");
                }
                sb.append("]");
                sendResponse(exchange,200,sb.toString(),"application/json");
            } catch (Exception ex) {
                sendResponse(exchange,500,ex.getMessage(),"text/plain");
            }
        });

        server.createContext("/api/report/csv", exchange -> {
            try {
                URI uri = exchange.getRequestURI();
                String q = uri.getQuery();
                String start = null, end = null;
                if (q != null) {
                    for (String part : q.split("&")) {
                        if (part.startsWith("start=")) start = part.substring(6);
                        if (part.startsWith("end=")) end = part.substring(4);
                    }
                }
                if (start == null || end == null) { sendResponse(exchange,400,"Missing dates","text/plain"); return; }
                ReportGenerator rg = new ReportGenerator();
                Map<Integer, ReportGenerator.Summary> report = rg.generate(LocalDate.parse(start), LocalDate.parse(end));
                StringBuilder sb = new StringBuilder();
                sb.append("id,name,department,daysPresent\n");
                for (var e : report.entrySet()) {
                    var s = e.getValue();
                    sb.append(String.format("%d,%s,%s,%d\n", e.getKey(), escapeCsv(s.name), escapeCsv(s.department), s.daysPresent));
                }
                Headers hdr = exchange.getResponseHeaders();
                hdr.set("Content-Type", "text/csv; charset=UTF-8");
                hdr.set("Content-Disposition", "attachment; filename=attendance_report.csv");
                sendResponse(exchange,200,sb.toString(),"text/csv");
            } catch (Exception ex) {
                sendResponse(exchange,500,ex.getMessage(),"text/plain");
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Web server running at http://localhost:8080/");
    }

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            Path file = WEB_ROOT.resolve(path.substring(1)).normalize();
            if (!file.startsWith(WEB_ROOT) || !Files.exists(file)) {
                sendResponse(exchange, 404, "Not found", "text/plain");
                return;
            }
            String ct = Files.probeContentType(file);
            byte[] data = Files.readAllBytes(file);
            exchange.getResponseHeaders().set("Content-Type", ct == null ? "application/octet-stream" : ct);
            exchange.sendResponseHeaders(200, data.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(data); }
        }
    }

    private static void sendResponse(HttpExchange exchange, int code, String body, String contentType) throws IOException {
        byte[] data = body.getBytes();
        Headers h = exchange.getResponseHeaders();
        h.set("Content-Type", contentType + ";charset=UTF-8");
        exchange.sendResponseHeaders(code, data.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(data); }
    }

    private static String parseJsonField(String body, String field) {
        if (body == null) return null;
        String key = "\"" + field + "\"\s*:\s*";
        int idx = body.indexOf("\"" + field + "\"");
        if (idx == -1) return null;
        int colon = body.indexOf(':', idx);
        if (colon == -1) return null;
        int startQuote = body.indexOf('"', colon);
        if (startQuote == -1) return null;
        int endQuote = body.indexOf('"', startQuote + 1);
        if (endQuote == -1) return null;
        return body.substring(startQuote + 1, endQuote);
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
