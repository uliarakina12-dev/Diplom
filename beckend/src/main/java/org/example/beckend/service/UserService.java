package org.example.beckend.service;


import lombok.RequiredArgsConstructor;
import org.example.beckend.entity.User;
import org.example.beckend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User findByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("User not found: " + login));
    }

    public void createTestUser(String login, String rawPassword) {
        if (userRepository.findByLogin(login).isEmpty()) {
            User user = User.builder()
                    .login(login)
                    .password(new BCryptPasswordEncoder().encode(rawPassword))
                    .enabled(true)
                    .build();
            userRepository.save(user);
        }
    }
}
