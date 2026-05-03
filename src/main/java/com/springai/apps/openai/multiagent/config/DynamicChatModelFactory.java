package com.springai.apps.openai.multiagent.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class DynamicChatModelFactory {

    private final Map<String, ChatModel> modelRegistry;

    public DynamicChatModelFactory(Map<String, ChatModel> availableModels) {
        this.modelRegistry = availableModels;
    }

    public ChatModel getModel(String providerId) {
        ChatModel model = modelRegistry.get(providerId);
        if (model == null) {
            // Buscar ignorando mayúsculas/minúsculas
            for (Map.Entry<String, ChatModel> entry : modelRegistry.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(providerId)) {
                    return entry.getValue();
                }
            }
            throw new IllegalArgumentException("Modelo no soportado o no configurado: " + providerId + ". Modelos disponibles: " + modelRegistry.keySet());
        }
        return model;
    }
}
