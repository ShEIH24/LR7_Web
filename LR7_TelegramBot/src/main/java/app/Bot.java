package app;

import java.util.concurrent.ThreadLocalRandom;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class Bot implements LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient client;

    public Bot(String token) {
        this.client = new OkHttpTelegramClient(token);
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        // "/random@my_bot что-то" -> "/random"
        String command = update.getMessage().getText().trim().split("\\s+")[0].split("@")[0];

        String answer = switch (command) {
            case "/start" -> "Привет! Отправь /random, чтобы получить случайное число.";
            case "/random" -> "Случайное число: " + ThreadLocalRandom.current().nextInt(1, 101);
            default -> "Неизвестная команда. Попробуй /random";
        };

        SendMessage message = SendMessage.builder()
                .chatId(update.getMessage().getChatId())
                .text(answer)
                .build();
        try {
            client.execute(message);
        } catch (TelegramApiException e) {
            System.err.println("Не удалось отправить сообщение: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        String token = System.getenv("BOT_TOKEN");
        if (token == null || token.isBlank()) {
            System.err.println("Задайте переменную окружения BOT_TOKEN");
            return;
        }
        try (TelegramBotsLongPollingApplication app = new TelegramBotsLongPollingApplication()) {
            app.registerBot(token, new Bot(token));
            System.out.println("Бот запущен");
            Thread.currentThread().join();
        }
    }
}
