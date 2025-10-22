package Mohaymen.Messenger.controller.message.dto;

import lombok.Data;

@Data
public class SendMessageDTO {
    private String content;
    private String receiver;
}
