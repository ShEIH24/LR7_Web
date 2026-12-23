package demo;

import java.util.concurrent.ThreadLocalRandom;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class RandomBot implements LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient client;

    public RandomBot(String token) {
        this.client = new OkHttpTelegramClient(token); //клиент для отправки сообщений
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return; //пропускаем всё, кроме текстовых сообщений
        }

        String[] parts = update.getMessage().getText().trim().split("\\s+");
        String command = parts[0].split("@")[0]; //в группах команда приходит как /random@имя_бота

        String answer = switch (command) {
            case "/start" -> "Привет! Отправьте /random или /random 10 50";
            case "/random" -> random(parts);
            default -> "Неизвестная команда. Попробуйте /random";
        };

        SendMessage message = SendMessage.builder()
                .chatId(update.getMessage().getChatId()) //отвечаем в тот же чат
                .text(answer)
                .build();
        try {
            client.execute(message); //отправляет ответ в telegram
        } catch (TelegramApiException e) {
            System.err.println("Не удалось отправить сообщение: " + e.getMessage());
        }
    }

    private String random(String[] parts) {
        int min = 1; //диапазон по умолчанию
        int max = 100;
        if (parts.length != 1) {
            if (parts.length != 3) {
                return "Формат: /random или /random 10 50";
            }
            try {
                min = Integer.parseInt(parts[1]);
                max = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                return "Границы должны быть целыми числами";
            }
        }
        if (min > max) {
            return "Первое число не должно быть больше второго";
        }
        //верхняя граница не включается, поэтому +1, а тип long защищает от переполнения
        long number = ThreadLocalRandom.current().nextLong(min, (long) max + 1);
        return "Случайное число: " + number;
    }

    public static void main(String[] args) throws Exception {
        String token = System.getenv("BOT_TOKEN"); //токен не храним в коде
        if (token == null || token.isBlank()) {
            System.err.println("Задайте переменную окружения BOT_TOKEN");
            return;
        }
        try (var application = new TelegramBotsLongPollingApplication()) {
            application.registerBot(token, new RandomBot(token)); //запускает получение обновлений
            System.out.println("Бот запущен");
            Thread.currentThread().join(); //не даёт программе завершиться
        }
    }
}
