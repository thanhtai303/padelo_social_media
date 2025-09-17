package com.example.padelo.services;

import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.Part;

@Service
public class OpenAIService {

    public String generateContent(String prompt, String imageUrl) {

        try (Client client = Client.builder()
                .httpOptions(HttpOptions.builder().apiVersion("v1").build()).location("us-central1")
                .build()) {

            GenerateContentResponse response = client.models.generateContent("gemini-2.5-flash", Content.fromParts(
                    Part.fromText(prompt),
                    Part.fromUri(imageUrl,
                            "image/jpeg")),
                    null);

            return response.text();
        }
    }
}
