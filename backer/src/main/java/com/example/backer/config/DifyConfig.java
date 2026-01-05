// backer/src/main/java/com/example/backer/config/DifyConfig.java
package com.example.backer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "dify")
public class DifyConfig {
    private Map<String, BotConfig> bots;

    @Data
    public static class BotConfig {
        private String url;
        private String apiKey;
    }

    public BotConfig getBot(String botName) {
        return bots.get(botName);
    }
}
