package app;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final List<User> users = List.of(
            new User(1, "Анна", "anna@example.com"),
            new User(2, "Иван", "ivan@example.com"),
            new User(3, "Мария", "maria@example.com"));

    @GetMapping
    public List<User> getUsers() {
        return users;
    }
}
