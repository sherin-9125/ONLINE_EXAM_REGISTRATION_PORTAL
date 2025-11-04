package onlineportal;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;


public class Server {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Serve index.html
        server.createContext("/", exchange -> {
            byte[] response = Files.readAllBytes(Paths.get("index.html"));
            exchange.getResponseHeaders().add("Content-Type", "text/html");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        });

        // Handle form submission
        server.createContext("/register", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
                BufferedReader br = new BufferedReader(isr);
                String formData = br.readLine();

                Map<String, String> params = parseForm(formData);
                Student s = new Student(params.get("name"), params.get("email"), params.get("course"), params.get("department"));
                FileHandler.save(s);

                String response = "<html><body style='font-family:Arial;text-align:center;margin-top:100px;'>" +
                        "<h2>Registration Successful!</h2>" +
                        "<p>Name: " + params.get("name") + "</p>" +
                        "<p>Email: " + params.get("email") + "</p>" +
                        "<p>Course: " + params.get("course") + "</p>" +
                        "<p>Department: " + params.get("department") + "</p>" +
                        "<a href='/'>Go Back</a></body></html>";

                exchange.getResponseHeaders().add("Content-Type", "text/html");
                exchange.sendResponseHeaders(200, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            }
        });

        // 👇 NEW: Handle viewing registrations
        server.createContext("/view", exchange -> {
            File file = new File("registrations.txt");
            StringBuilder html = new StringBuilder();
            html.append("<html><head><title>Registered Students</title>")
                .append("<style>")
                .append("body {font-family:Arial;background:#f2f2f2;text-align:center;margin-top:50px;}")
                .append("table {margin:auto;border-collapse:collapse;width:70%;}")
                .append("th, td {border:1px solid #ccc;padding:10px;}")
                .append("th {background:#007bff;color:white;}")
                .append("tr:nth-child(even){background:#f9f9f9;}")
                .append("a {display:inline-block;margin-top:20px;color:#007bff;text-decoration:none;}")
                .append("</style></head><body>")
                .append("<h2>Registered Students</h2>")
                .append("<table><tr><th>Name</th><th>Email</th><th>Course</th><th>Department</th></tr>");

            if (file.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length == 4) {
                            html.append("<tr>")
                                .append("<td>").append(parts[0]).append("</td>")
                                .append("<td>").append(parts[1]).append("</td>")
                                .append("<td>").append(parts[2]).append("</td>")
                                .append("<td>").append(parts[3]).append("</td>")
                                .append("</tr>");
                        }
                    }
                }
            } else {
                html.append("<tr><td colspan='4'>No registrations yet.</td></tr>");
            }

            html.append("</table><a href='/'>Go Back</a></body></html>");

            byte[] response = html.toString().getBytes();
            exchange.getResponseHeaders().add("Content-Type", "text/html");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Server running at http://localhost:" + port);
    }

    private static Map<String, String> parseForm(String formData) {
        Map<String, String> params = new HashMap<>();
        if (formData == null || formData.isEmpty()) return params;
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            if (kv.length == 2) {
            	params.put(
            		    URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
            		    URLDecoder.decode(kv[1], StandardCharsets.UTF_8)
            		);

            }
        }
        return params;
    }


    }

