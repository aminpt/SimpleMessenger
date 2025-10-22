package Mohaymen.Messenger.controller.message.dto;

import Mohaymen.Messenger.controller.user.UserDTO;
import Mohaymen.Messenger.model.Message;
import Mohaymen.Messenger.model.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewMessageDTO {
    private String uuid;
    private String content;
    private UserDTO sender;
    private UserDTO receiver;
    private Instant createdAt;
    private MessageStatus status;

    public static ViewMessageDTO of(Message message){
        ViewMessageDTO dto = new ViewMessageDTO();
        dto.setUuid(message.getUuid());
        dto.setContent(message.getContent());
        dto.setSender(UserDTO.of(message.getSender()));
        dto.setCreatedAt(message.getCreatedAt());
        dto.setReceiver(UserDTO.of(message.getReceiver()));
        dto.setStatus(message.getStatus());
        return dto;

    }
}
