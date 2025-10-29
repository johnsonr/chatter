package com.embabel.chatter;

import com.embabel.agent.api.annotation.Action;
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
import com.embabel.common.ai.prompt.PromptContributor;
import org.jetbrains.annotations.NotNull;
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

record Command(
        String command
) implements PromptContributor {

    @NotNull
    @Override
    public String contribution() {
        return "IMPORTANT: Follow this command: %s".formatted(command);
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
        context.addObject(new Command("Tell a joke"));
        return ConversationContinues.with(assistantMessage);
    }

    @Action(
            pre = {SHOULD_RESPOND},
            canRerun = true)
    protected ConversationStatus respondWithCommand(
            Conversation conversation,
            Command command,
            ActionContext context
    ) {
        System.out.println("Handling command: " + command.command());
        var assistantMessage = context.ai()
                .withLlm(properties.llm())
                .withPromptContributor(command)
                .withPromptContributor(properties.persona())
                .withTemplate(properties.promptTemplate())
                .respondWithSystemPrompt(
                        conversation,
                        Map.of(
//                                "formattedContext" , formattedContext,
                        )
                );
        context.hide(command);
        return handle(context, conversation, ConversationContinues.with(assistantMessage));
    }
}
