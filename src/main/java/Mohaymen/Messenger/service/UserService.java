package Mohaymen.Messenger.service;

import Mohaymen.Messenger.Exception.ResponseException;
import Mohaymen.Messenger.config.MessageProvider;
import Mohaymen.Messenger.controller.auth.dto.AuthUserDTO;
import Mohaymen.Messenger.model.User;
import Mohaymen.Messenger.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final MessageProvider messageProvider;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    public UserService(UserRepository userRepository, MessageProvider messageProvider, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.messageProvider = messageProvider;

        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(AuthUserDTO authUserDTO) {
        String username = authUserDTO.getUsername();
        String password = authUserDTO.getPassword();
        if (userRepository.findByUsername(username).isPresent()) {
            throw ResponseException.of(messageProvider.getMessage("user.already.exist.error"), HttpStatus.NOT_ACCEPTABLE);
        }
        return userRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode(password)).build());
    }

    public User findByUsername(String username) throws ResponseException {
        return userRepository.findByUsername(username).orElseThrow(() ->
                ResponseException.of(messageProvider.getMessage("user.notfound.error"), HttpStatus.NOT_FOUND));
    }
}
