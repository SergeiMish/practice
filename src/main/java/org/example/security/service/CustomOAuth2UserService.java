package org.example.security.service;

import lombok.RequiredArgsConstructor;
import org.example.model.Role;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);
    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        if (email == null || email.isBlank()) {
            email = oAuth2User.getAttribute("login") + "@github.com";
        }

        String username = oAuth2User.getAttribute("login");

        Role role = email.toLowerCase().endsWith("@admin.com") ? Role.SUPER_ADMIN : Role.USER;

        User user = userRepository.findByUsername(username)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setUsername(username);
                    newUser.setPassword("");
                    newUser.setRole(role);
                    newUser.setAccountNonLocked(true);
                    newUser.setFailedAttempt(0);
                    log.info("🔐 Создан OAuth2 пользователь: {}, роль: {}", username, role);
                    return userRepository.save(newUser);
                });


        log.info("✅ Успешный вход через OAuth2: {}, email: {}, роль: {}", username, email, user.getRole());

        var authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole())
        );

        return new DefaultOAuth2User(authorities, oAuth2User.getAttributes(), "login");
    }
}
