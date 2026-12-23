package demo;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController //результат методов сразу пишется в тело ответа
@RequestMapping("/users") //общий адрес контроллера
public class UserController {

    private final List<User> users = List.of( //данные в памяти вместо базы
            new User(1, "Анна", "anna@example.com"),
            new User(2, "Борис", "boris@example.com"),
            new User(3, "Виктор", "victor@example.com")
    );

    @GetMapping //обрабатывает get /users
    public List<User> getUsers() {
        return users; //spring сам преобразует список в json
    }
}
