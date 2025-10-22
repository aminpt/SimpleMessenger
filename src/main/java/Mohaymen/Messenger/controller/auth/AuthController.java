package Mohaymen.Messenger.controller.auth;

import Mohaymen.Messenger.Exception.ResponseException;
import Mohaymen.Messenger.config.MessageProvider;
import Mohaymen.Messenger.controller.auth.dto.AuthResponseDTO;
import Mohaymen.Messenger.controller.auth.dto.AuthUserDTO;
import Mohaymen.Messenger.model.User;
import Mohaymen.Messenger.security.JwtUtil;
import Mohaymen.Messenger.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
public class AuthController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private MessageProvider messageProvider;


    @PostMapping("/register")
    public ResponseEntity<?> createUser(@RequestBody AuthUserDTO authUserDTO) {
        User user = userService.registerUser(authUserDTO);
        String token = jwtUtil.generateToken(user.getUsername());
        AuthResponseDTO response = AuthResponseDTO.builder()
                .uuid(user.getUuid())
                .username(user.getUsername())
                .token(token)
                .build();
        return ResponseEntity.ok(response);
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthUserDTO authUserDTO) {
        User user = userService.findByUsername(authUserDTO.getUsername());
        if (!passwordEncoder.matches(authUserDTO.getPassword(), user.getPassword())) {
            throw  ResponseException.of(messageProvider.getMessage("invalid.password"), HttpStatus.UNAUTHORIZED);
        }
        String token = jwtUtil.generateToken(user.getUsername());
        AuthResponseDTO response = AuthResponseDTO.builder()
                .uuid(user.getUuid())
                .username(user.getUsername())
                .token(token)
                .build();

        return ResponseEntity.ok(response);
    }

}
