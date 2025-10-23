package com.kapitalbank.sms.config;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;

/**
 * Application configuration manager
 */
public class AppConfig {
    private final Config config;

    public AppConfig() {
        this.config = ConfigFactory.load();
    }

    public AppConfig(Config config) {
        this.config = config;
    }

    public String getTelegramApiToken() {
        return config.getString("telegram.api.token");
    }

    public String getTelegramApiUrl() {
        return config.hasPath("telegram.api.url")
            ? config.getString("telegram.api.url")
            : "https://gatewayapi.telegram.org";
    }

    public String getCallbackUrl() {
        return config.hasPath("telegram.callback.url")
            ? config.getString("telegram.callback.url")
            : null;
    }

    public int getConnectionTimeout() {
        return config.hasPath("http.connection.timeout")
            ? config.getInt("http.connection.timeout")
            : 30;
    }

    public int getReadTimeout() {
        return config.hasPath("http.read.timeout")
            ? config.getInt("http.read.timeout")
            : 30;
    }

    public boolean isAnalyticsEnabled() {
        return config.hasPath("analytics.enabled")
            ? config.getBoolean("analytics.enabled")
            : true;
    }

    public String getAnalyticsLogPath() {
        return config.hasPath("analytics.log.path")
            ? config.getString("analytics.log.path")
            : "logs/sms-analytics.log";
    }
}
