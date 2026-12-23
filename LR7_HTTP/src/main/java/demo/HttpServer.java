package demo;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringWriter;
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
        ExecutorService pool = Executors.newFixedThreadPool(10); //пул потоков для клиентов
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Сервер запущен: http://localhost:" + PORT + "/users");
            while (true) {
                Socket socket = server.accept(); //ждёт новое подключение
                pool.submit(() -> handle(socket)); //обрабатывает клиента в отдельном потоке
            }
        }
    }

    private static Configuration createConfiguration() {
        Configuration config = new Configuration(Configuration.VERSION_2_3_34);
        config.setClassLoaderForTemplateLoading(HttpServer.class.getClassLoader(), "templates"); //шаблоны лежат в resources/templates
        config.setDefaultEncoding("UTF-8");
        return config;
    }

    private static void handle(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            socket.setSoTimeout(5000); //не даёт молчащему клиенту занять поток навсегда
            String requestLine = in.readLine(); //пример строки: GET /users HTTP/1.1
            if (requestLine == null) {
                return;
            }

            String header;
            while ((header = in.readLine()) != null && !header.isEmpty()) {
                //заголовки здесь не нужны, просто дочитываем их до пустой строки
            }

            String[] parts = requestLine.split(" ");
            if (parts.length < 3) {
                send(out, "400 Bad Request", "<h1>400</h1>");
            } else if (!parts[0].equals("GET")) {
                send(out, "405 Method Not Allowed", "<h1>405</h1>");
            } else if (parts[1].equals("/") || parts[1].equals("/users")) {
                send(out, "200 OK", renderUsers());
            } else {
                send(out, "404 Not Found", "<h1>404</h1>");
            }
        } catch (IOException | TemplateException e) {
            System.err.println("Ошибка обработки запроса: " + e.getMessage());
        }
    }

    private static String renderUsers() throws IOException, TemplateException {
        Template template = TEMPLATES.getTemplate("users.ftlh"); //расширение ftlh включает экранирование html
        Map<String, Object> model = Map.of("users", List.of("Анна", "Борис", "Виктор")); //данные для шаблона
        StringWriter writer = new StringWriter();
        template.process(model, writer); //подставляет данные в шаблон
        return writer.toString();
    }

    private static void send(OutputStream out, String status, String html) throws IOException {
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + status + "\r\n"
                + "Content-Type: text/html; charset=UTF-8\r\n"
                //длина считается в байтах, а не в символах, это важно для кириллицы
                + "Content-Length: " + body.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n"; //пустая строка отделяет заголовки от тела
        out.write(headers.getBytes(StandardCharsets.US_ASCII));
        out.write(body);
        out.flush();
    }
}
