package Mohaymen.Messenger.service;

import Mohaymen.Messenger.Exception.ResponseException;
import Mohaymen.Messenger.config.MessageProvider;
import Mohaymen.Messenger.model.Conversation;
import Mohaymen.Messenger.model.User;
import Mohaymen.Messenger.repository.ConversationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final UserService userService;
    private final MessageProvider messageProvider;

    public ConversationService(ConversationRepository conversationRepository, UserService userService, MessageProvider messageProvider) {
        this.conversationRepository = conversationRepository;
        this.userService = userService;

        this.messageProvider = messageProvider;
    }

    public Conversation save(Conversation conversation) {
        return conversationRepository.save(conversation);
    }

    public void remove(Conversation conversation) {
        conversationRepository.delete(conversation);
    }

    public Conversation findByUuid(String uid) {
        return conversationRepository.findByUuid(uid).orElseThrow(() ->
                ResponseException.of(messageProvider.getMessage("conversation.notfound.error"), HttpStatus.NOT_FOUND)
        );
    }

    public Optional<Conversation> findConversationBetweenTwoUser(User user1, User user2) {
        return conversationRepository.findConversationBetweenTwoUser(user1, user2);
    }

    public Page<Conversation> findAllConversationsByUser(String username, int page, int size) {
        User user = userService.findByUsername(username);
        Pageable pageable = PageRequest.of(page, size);
        return conversationRepository.findConversationsByUser(user, pageable);
    }
}
