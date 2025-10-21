package com.capfer.exchagerate.client;

import com.capfer.exchagerate.exception.ServiceException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CbrClient {

    private final OkHttpClient okHttpClient;
    private final StringRedisTemplate redisTemplate;

    @Value(value = "${cbr.currency-rates-xml-url}")
    private String cbrCurrencyRatesXmlUrl;

    public CbrClient(OkHttpClient okHttpClient, StringRedisTemplate redisTemplate) {
        this.okHttpClient = okHttpClient;
        this.redisTemplate = redisTemplate;
    }

    @Nullable
    public String getCbrCurrencyRatesXmlUrl() throws ServiceException {
        Request request = new Request.Builder()
                .url(cbrCurrencyRatesXmlUrl)
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                return null;
            }
            String bodyString = responseBody.string();
            return bodyString;
        } catch (IOException e) {
            throw new ServiceException("Ошибка получения курсов валют", e);
        }
    }
}
