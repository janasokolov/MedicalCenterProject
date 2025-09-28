package com.example.medicalcenterproject.config;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import lombok.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class OpenAIConfig {
    @Bean
    public OpenAIClient openAIClient(Environment env) {
        String apiKey = env.getProperty("openai.api.key");
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getenv("OPENAI_API_KEY");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "OpenAI API key is not configured. Set 'openai.api.key' or env var OPENAI_API_KEY."
            );
        }
        return OpenAIOkHttpClient.builder().apiKey(apiKey).build();
    }
}
