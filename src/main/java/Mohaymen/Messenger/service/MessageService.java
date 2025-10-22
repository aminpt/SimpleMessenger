package Mohaymen.Messenger.service;

import Mohaymen.Messenger.Exception.ResponseException;
import Mohaymen.Messenger.config.MessageProvider;
import Mohaymen.Messenger.controller.message.dto.SendMessageDTO;
import Mohaymen.Messenger.model.Conversation;
import Mohaymen.Messenger.model.Message;
import Mohaymen.Messenger.model.MessageStatus;
import Mohaymen.Messenger.model.User;
import Mohaymen.Messenger.repository.MessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final UserService userService;
    private final ConversationService conversationService;
    private final MessageProvider messageProvider;

    public MessageService(MessageRepository messageRepository, UserService userService, ConversationService conversationService, MessageProvider messageProvider) {
        this.messageRepository = messageRepository;
        this.userService = userService;
        this.conversationService = conversationService;
        this.messageProvider = messageProvider;
    }

    public void deleteMessage(Message message) {
        messageRepository.delete(message);
    }

    public Page<Message> getMessagesByConversation(String conversationUuid, int page, int size) {
        Conversation conversation = conversationService.findByUuid(conversationUuid);

        Pageable pageable = PageRequest.of(page, size);

        return messageRepository.findByConversationOrderByCreatedAtDesc(conversation, pageable);
    }

    public Message findByUuid(String uuid) {
        return messageRepository.findByUuid(uuid).orElseThrow(
                () -> ResponseException.of(messageProvider.getMessage("message.notfound.error"), HttpStatus.NOT_FOUND)
        );
    }

    private void changeMessagesStatus(List<Message> messages, MessageStatus status) {
        messages.forEach(message -> {
            message.setStatus(status);
        });
        messageRepository.saveAll(messages);
    }

    public void makeMessagesSeen(List<Message> messages, String receiverUsername) {
        List<Message> allSentMessages = messages.stream()
                .filter(message -> !message.getStatus().equals(MessageStatus.SEEN)
                        && !message.getSender().getUsername().equals(receiverUsername))
                .toList();
        changeMessagesStatus(allSentMessages, MessageStatus.SEEN);
    }

    public void makeMessageOfConversationDelivered(Conversation conversation, String receiverUsername) {
        List<Message> allSentMessages = conversation.getMessages().stream()
                .filter(message -> message.getStatus().equals(MessageStatus.SENT)
                        && !message.getSender().getUsername().equals(receiverUsername))
                .toList();
        changeMessagesStatus(allSentMessages, MessageStatus.DELIVERED);
    }


    public Message sendMessage(SendMessageDTO dto, String senderUsername) {
        User sender = userService.findByUsername(senderUsername);
        User receiver = userService.findByUsername(dto.getReceiver());
        Conversation conversation = conversationService.findConversationBetweenTwoUser(sender, receiver).orElseGet(
                () -> Conversation
                       .builder()
                       .user1(sender).user2(receiver)
                       .build()
        );
        Message message = Message
                .builder()
                .sender(sender)
                .receiver(receiver)
                .conversation(conversation)
                .createdAt(Instant.now())
                .content(dto.getContent())
                .status(MessageStatus.SENT)
                .build();

        conversation.setLastMessageTime(message.getCreatedAt());
        conversationService.save(conversation);
        return messageRepository.save(message);
    }
}
