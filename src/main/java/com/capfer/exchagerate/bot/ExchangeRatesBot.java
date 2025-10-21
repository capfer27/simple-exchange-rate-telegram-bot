package com.capfer.exchagerate.bot;

import com.capfer.exchagerate.exception.ServiceException;
import com.capfer.exchagerate.service.ExchangeRateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDate;

@Component
@ComponentScan(basePackages = "{com.capfer.exchangerate}")
public class ExchangeRatesBot extends TelegramLongPollingBot {

    record Currency (String name){}

    private static final Logger LOGGER = LoggerFactory.getLogger(ExchangeRatesBot.class);

    private static final String START = "/start";
    private static final String USD = "/usd";
    private static final String EUR = "/eur";
    private static final String HELP = "/help";

    @Autowired
    private ExchangeRateService exchangeRateService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public ExchangeRatesBot(@Value(value = "${telegram-bots.bot-token}") String botToken) {
        super(botToken);
    }

    @Override
    public void onUpdateReceived(Update update) {
        final Message message = update.getMessage();
        if (!update.hasMessage() || !message.hasText()) {
            return;
        }

        String messageText = message.getText();
        long chatId = message.getChatId();
        switch (messageText) {
            case START -> startCommand(chatId, message.getChat().getUserName());
            case USD -> usdCommand(chatId, new Currency("доллара"));
            case EUR -> eurCommand(chatId, new Currency("евро"));
            case HELP -> helpCommand(chatId);
            default -> unknownCommand(chatId);
        }
    }

    @Override
    public String getBotUsername() {
        return "caito25_bot";
    }

    private void startCommand(Long chatId, String username) {
        String text = """
                Добро пожаловать в бот, %s!
                
                Здесь Вы можете узнать официальные курсы валют на сегодня, установленные ЦБ РФ.
                
                Для этого воспользуйтесь командами:
                /usd - курс доллара
                /eur - курс евро
                
                Дополнительные команды:
                /help- получение справки
                """;

        String formattedText = String.format(text, username);
        sendMessage(chatId, formattedText);
    }

    private void usdCommand(Long chatId, Currency currency) {
        executeCommand(chatId, currency);
    }

    private void eurCommand(Long chatId, Currency currency) {
        executeCommand(chatId, currency);
    }

    private void executeCommand(Long chatId, Currency currency) {
        String formattedText;
        try {
            String exchangeRate = exchangeRateService.getUSDExchangeRate();
            String text = "Курс %s на %s составляет %s рублей";
            formattedText = String.format(currency.name, text, LocalDate.now(), exchangeRate);
        } catch (ServiceException e) {
            LOGGER.info("Ошибка получения курс " + currency.name , e);
            formattedText = "Не удалось получить текущий курс " + currency.name + "." + "Попробуйте позже";
        }

        sendMessage(chatId, formattedText);
    }


    private void helpCommand(Long chatId) {
        String text = """
                Справочная информация по боту
                
                Для получения текущих курсов валют воспользуйтесь командами:
                /usd - курс доллара
                /eur - курс евро
                """;

        sendMessage(chatId, text);
    }

    public void unknownCommand(Long chatId) {
        String text = "Не удалось распознать команду!";
        sendMessage(chatId, text);
    }

    private void sendMessage(Long chatId, String text) {
        String chatIdStr = String.valueOf(chatId);
        SendMessage message = new SendMessage(chatIdStr, text);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            LOGGER.info("Ошибка отправки сообщения", e);
        }
    }
}
