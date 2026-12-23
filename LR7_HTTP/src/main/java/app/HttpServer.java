package app;

import freemarker.template.Configuration;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HttpServer {

    private static final int PORT = 8081;
    private static final Configuration TEMPLATES = createConfiguration();

    public static void main(String[] args) throws IOException {
        ExecutorService pool = Executors.newFixedThreadPool(10);
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Сервер запущен: http://localhost:" + PORT);
            while (true) {
                Socket socket = server.accept();
                pool.submit(() -> handle(socket));
            }
        }
    }

    private static Configuration createConfiguration() {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_34);
        cfg.setClassLoaderForTemplateLoading(HttpServer.class.getClassLoader(), "templates");
        cfg.setDefaultEncoding("UTF-8");
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        return cfg;
    }

    private static void handle(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            socket.setSoTimeout(5000);
            String requestLine = in.readLine();
            if (requestLine == null) return;

            // дочитываем заголовки до пустой строки
            String header;
            while ((header = in.readLine()) != null && !header.isEmpty()) { }

            String[] parts = requestLine.split(" ");
            if (parts.length < 3) {
                send(out, "400 Bad Request", "<h1>400</h1>");
            } else if (!parts[0].equals("GET")) {
                send(out, "405 Method Not Allowed", "<h1>405</h1>");
            } else if (parts[1].equals("/") || parts[1].equals("/users")) {
                String html = render("users.ftlh", Map.of(
                        "title", "Пользователи",
                        "users", List.of("Анна", "Иван", "Мария")));
                send(out, "200 OK", html);
            } else {
                String html = render("404.ftlh", Map.of("path", parts[1]));
                send(out, "404 Not Found", html);
            }
        } catch (IOException | TemplateException e) {
            System.err.println("Ошибка обработки запроса: " + e.getMessage());
        }
    }

    private static String render(String name, Map<String, Object> model)
            throws IOException, TemplateException {
        StringWriter writer = new StringWriter();
        TEMPLATES.getTemplate(name).process(model, writer);
        return writer.toString();
    }

    private static void send(OutputStream out, String status, String html) throws IOException {
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + status + "\r\n"
                + "Content-Type: text/html; charset=UTF-8\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Connection: close\r\n\r\n";
        out.write(headers.getBytes(StandardCharsets.US_ASCII));
        out.write(body);
        out.flush();
    }
}
