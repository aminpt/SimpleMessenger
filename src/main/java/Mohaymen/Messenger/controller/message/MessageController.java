package Mohaymen.Messenger.controller.message;

import Mohaymen.Messenger.controller.message.dto.SendMessageDTO;
import Mohaymen.Messenger.controller.message.dto.ViewMessageDTO;
import Mohaymen.Messenger.model.Message;
import Mohaymen.Messenger.service.MessageService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/messages")
public class MessageController {
    private final MessageService messageService;
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/send")
    public ViewMessageDTO sendMessage(@RequestBody SendMessageDTO sendMessageDTO, Authentication authentication) {
        String authenticatedUsername = authentication.getName();

        Message message = messageService.sendMessage(sendMessageDTO, authenticatedUsername);
        return ViewMessageDTO.of(message);
    }
    @DeleteMapping("/{uuid}")
    public void deleteMessage(@PathVariable String uuid) {
        Message message = messageService.findByUuid(uuid);
        messageService.deleteMessage(message);
    }
}
