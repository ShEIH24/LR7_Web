package demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication //включает автонастройку и поиск компонентов
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args); //запускает встроенный сервер на порту 8080
    }
}
