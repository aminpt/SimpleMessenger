package Mohaymen.Messenger.controller.conversation.dto;

import Mohaymen.Messenger.model.Conversation;
import Mohaymen.Messenger.model.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConversationDTO {
    private String uuid;
    private String contactName;
    private int unreadCount;

    public static ConversationDTO of(Conversation conversation, String username) {
        ConversationDTO conversationDTO = new ConversationDTO();
        conversationDTO.setUuid(conversation.getUuid());
        conversationDTO.setContactName(conversation.getUser1().getUsername().equals(username) ?
                conversation.getUser2().getUsername() : conversation.getUser1().getUsername());
        conversationDTO.setUnreadCount(conversation
                .getMessages()
                .stream()
                .filter(message -> !message.getStatus().equals(MessageStatus.SEEN)
                        && !message.getSender().getUsername().equals(username))
                .toList().size());
        return conversationDTO;
    }
}
