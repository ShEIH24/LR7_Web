package demo;

public record User(long id, String name, String email) { //объект пользователя, в ответе станет json
}
