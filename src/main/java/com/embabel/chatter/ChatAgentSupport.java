package com.embabel.chatter;

import com.embabel.agent.api.annotation.AchievesGoal;
import com.embabel.agent.api.annotation.Action;
import com.embabel.agent.api.annotation.Condition;
import com.embabel.agent.api.common.ActionContext;
import com.embabel.agent.api.common.OperationContext;
import com.embabel.chat.AssistantMessage;
import com.embabel.chat.Conversation;
import com.embabel.chat.UserMessage;
import com.embabel.chat.agent.ConversationContinues;
import com.embabel.chat.agent.ConversationOver;
import com.embabel.chat.agent.ConversationStatus;

public abstract class ChatAgentSupport {

    protected final String SHOULD_RESPOND = "ChatAgentSupport.shouldRespond";

    @Condition(name = SHOULD_RESPOND)
    protected boolean shouldRespond(OperationContext context) {
        return context.lastResult() instanceof UserMessage;
    }

    @Action(canRerun = true, pre = {SHOULD_RESPOND})
    protected ConversationStatus respond(
            Conversation conversation,
            ActionContext context
    ) {
        return handle(context, conversation,
                doRespond(conversation, context));
    }

    protected ConversationStatus handle(
            ActionContext context,
            Conversation conversation,
            ConversationStatus conversationStatus) {
        switch (conversationStatus) {
            case ConversationOver co -> {
                return conversationStatus;
            }

            case ConversationContinues cc -> {
                conversation.addMessage(cc.getAssistantMessage());
                context.sendMessage(cc.getAssistantMessage());
                return cc;
            }
        }
    }

    protected abstract ConversationStatus doRespond(Conversation conversation, ActionContext context);

    @AchievesGoal(description = "Conversation completed")
    @Action
    ConversationOver respondAndTerminate(
            ConversationOver conversationOver,
            Conversation conversation,
            ActionContext context) {
        context.sendMessage(new AssistantMessage("Conversation over: " + conversationOver.getReason()));
        return conversationOver;
    }

}
