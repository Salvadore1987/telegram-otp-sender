package com.kapitalbank.sms.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Spring Boot configuration for the Telegram SMS Sender application.
 *
 * Configures:
 * - Configuration properties
 * - WebClient with proper timeouts and headers
 * - AOP for cross-cutting concerns
 */
@Configuration
@EnableConfigurationProperties({TelegramProperties.class, SmsAnalyticsProperties.class})
@EnableAspectJAutoProxy
@RequiredArgsConstructor
public class ApplicationConfig {

    private final TelegramProperties telegramProperties;

    /**
     * Configures WebClient for making HTTP requests to Telegram Gateway API.
     *
     * Features:
     * - Connection pooling with Reactor Netty
     * - Configurable timeouts (connect, read, write)
     * - Bearer token authentication
     * - JSON content type defaults
     *
     * @return configured WebClient instance
     */
    @Bean
    public WebClient webClient() {
        // Configure Reactor Netty HTTP client with timeouts
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS,
                        (int) telegramProperties.getHttpClient().getConnectTimeout().toMillis())
                .responseTimeout(telegramProperties.getHttpClient().getReadTimeout())
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(
                                telegramProperties.getHttpClient().getReadTimeout().toSeconds(),
                                TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(
                                telegramProperties.getHttpClient().getWriteTimeout().toSeconds(),
                                TimeUnit.SECONDS)));

        return WebClient.builder()
                .baseUrl(telegramProperties.getApi().getUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader(HttpHeaders.AUTHORIZATION,
                        "Bearer " + telegramProperties.getApi().getToken())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
