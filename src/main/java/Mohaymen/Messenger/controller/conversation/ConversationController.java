package Mohaymen.Messenger.controller.conversation;

import Mohaymen.Messenger.Exception.ResponseException;
import Mohaymen.Messenger.config.MessageProvider;
import Mohaymen.Messenger.controller.conversation.dto.ConversationDTO;
import Mohaymen.Messenger.controller.message.dto.ViewMessageDTO;
import Mohaymen.Messenger.model.Conversation;
import Mohaymen.Messenger.model.Message;
import Mohaymen.Messenger.service.ConversationService;
import Mohaymen.Messenger.service.MessageService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/conversations")
public class ConversationController {
    private final ConversationService conversationService;
    private final MessageService messageService;
    private final MessageProvider messageProvider;
    public ConversationController(ConversationService conversationService, MessageService messageService, MessageProvider messageProvider) {
        this.conversationService = conversationService;
        this.messageService = messageService;
        this.messageProvider = messageProvider;
    }

    @GetMapping
    public ResponseEntity<Page<ConversationDTO>> getAllConversationsOfUser(Authentication authentication,
                                                                           @RequestParam(defaultValue = "0") int page,
                                                                           @RequestParam(defaultValue = "10") int size) {
        String username = authentication.getName();
        Page<Conversation> conversationPages = conversationService.findAllConversationsByUser(username, page, size);
        List<Conversation> conversations = conversationPages.getContent();
        conversations.forEach(conversation -> {
            messageService.makeMessageOfConversationDelivered(conversation, username);
        });

        Page<ConversationDTO> dtoPage = conversationPages
                .map(conversation -> ConversationDTO.of(conversation, username));

        return ResponseEntity.ok(dtoPage);

    }

    @GetMapping("/{uuid}/messages")
    public ResponseEntity<Page<ViewMessageDTO>> getMessagesByConversation(@PathVariable String uuid,
                                                                          @RequestParam(defaultValue = "0") int page,
                                                                          @RequestParam(defaultValue = "10") int size,
                                                                          Authentication authentication) {
        String username = authentication.getName();
        checkAccessToConversation(username, uuid);
        Page<Message> messagePages = messageService.getMessagesByConversation(uuid, page, size);
        messageService.makeMessagesSeen(messagePages.getContent(), username);
        Page<ViewMessageDTO> dtoPage = messagePages
                .map(ViewMessageDTO::of);
        return ResponseEntity.ok(dtoPage);
    }

    @DeleteMapping("/{uuid}")
    public void deleteConversation(@PathVariable String uuid) {
        Conversation conversation = conversationService.findByUuid(uuid);
        conversationService.remove(conversation);
    }

    private void checkAccessToConversation(String username, String uuid) {
        Conversation conversation = conversationService.findByUuid(uuid);
        if (!conversation.getUser1().getUsername().equals(username)
                && !conversation.getUser2().getUsername().equals(username)) {
           throw ResponseException.of(messageProvider.getMessage("conversation.access.denied"), HttpStatus.FORBIDDEN);
        }
    }
}
