package Mohaymen.Messenger.controller.user;

import Mohaymen.Messenger.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDTO {
    private String uuid;
    private String username;

    public static UserDTO of(User user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setUuid(user.getUuid());
        userDTO.setUsername(user.getUsername());
        return userDTO;
    }
}
