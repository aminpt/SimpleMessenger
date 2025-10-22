package Mohaymen.Messenger.controller.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponseDTO {
    private String token;
    private String uuid;
    private String username;
}
