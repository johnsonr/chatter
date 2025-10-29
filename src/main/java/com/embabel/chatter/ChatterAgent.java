package com.embabel.chatter;

import com.embabel.agent.api.annotation.Agent;
import com.embabel.agent.api.common.ActionContext;
import com.embabel.agent.core.AgentPlatform;
import com.embabel.agent.prompt.persona.Persona;
import com.embabel.chat.Chatbot;
import com.embabel.chat.Conversation;
import com.embabel.chat.agent.AgentProcessChatbot;
import com.embabel.chat.agent.ConversationContinues;
import com.embabel.chat.agent.ConversationStatus;
import com.embabel.common.ai.model.LlmOptions;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@ConfigurationProperties(prefix = "chatter")
record ChatterProperties(
        Persona persona,
        String promptTemplate,
        LlmOptions llm
) {
}

@Configuration
class ChatConfiguration {

    @Bean
    Chatbot chatbot(AgentPlatform agentPlatform) {
        return AgentProcessChatbot.withAgentByName(
                agentPlatform,
                "ChatterAgent"
        );
    }
}

@Agent(description = "Chat Agent")
class ChatterAgent extends ChatAgentSupport {

    private final ChatterProperties properties;

    ChatterAgent(ChatterProperties properties) {
        this.properties = properties;
    }

    @Override
    protected ConversationStatus doRespond(Conversation conversation, ActionContext context) {
        var assistantMessage = context.ai()
                .withLlm(properties.llm())
                .withPromptContributor(properties.persona())
                .withTemplate(properties.promptTemplate())
                .respondWithSystemPrompt(
                        conversation,
                        Map.of(
//                                "formattedContext" , formattedContext,
                        )
                );
        return ConversationContinues.with(assistantMessage);
    }
}
