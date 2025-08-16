package com.example.ocr.client;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.cloud.documentai.v1.DocumentProcessorServiceClient;
import com.google.cloud.documentai.v1.DocumentProcessorServiceSettings;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DocumentAiConfig {

    @Bean
    public DocumentProcessorServiceClient documentProcessorServiceClient() throws IOException {
        // Uses GOOGLE_APPLICATION_CREDENTIALS env variable for auth
        DocumentProcessorServiceSettings settings =
                DocumentProcessorServiceSettings.newBuilder().build();
        return DocumentProcessorServiceClient.create(settings);
    }
}
