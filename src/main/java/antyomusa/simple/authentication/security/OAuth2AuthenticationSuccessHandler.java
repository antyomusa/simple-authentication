package antyomusa.simple.authentication.security;

import antyomusa.simple.authentication.exception.DataNotFoundException;
import antyomusa.simple.authentication.model.Role;
import antyomusa.simple.authentication.model.User;
import antyomusa.simple.authentication.repository.RoleRepository;
import antyomusa.simple.authentication.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Component
public class OAuth2AuthenticationSuccessHandler
        implements org.springframework.security.web.authentication.AuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Value("${app.oauth2.redirect-success}")
    private String redirectSuccess;

    public OAuth2AuthenticationSuccessHandler(JwtService jwtService, UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = oauthToken.getPrincipal();

        String provider = oauthToken.getAuthorizedClientRegistrationId();
        String providerId = oAuth2User.getAttribute("sub");
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        String firstName = oAuth2User.getAttribute("given_name");
        String lastName = oAuth2User.getAttribute("family_name");

        if (firstName == null || lastName == null) {
            String[] parts = name != null ? name.split(" ", 2) : new String[]{email, ""};
            firstName = parts[0];
            lastName = parts.length > 1 ? parts[1] : "";
        }

        String finalFirstName = firstName;
        String finalLastName = lastName;
        User user = userRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> {
                    // if empty, find by email
                    return userRepository.findByEmail(email)
                            .map(existingUser -> {
                                // Update provider info if empty
                                existingUser.setProvider(provider);
                                existingUser.setProviderId(providerId);
                                return userRepository.save(existingUser);
                            })
                            .orElseGet(() -> {
                                User newUser = new User();
                                newUser.setEmail(email);
                                newUser.setFirstname(finalFirstName);
                                newUser.setLastname(finalLastName);
                                newUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                                newUser.setProvider(provider);
                                newUser.setProviderId(providerId);
                                newUser.setStatus("Y");

                                try {
                                    Role role = roleRepository.findById(1L)
                                            .orElseThrow(DataNotFoundException::new);
                                    newUser.setRoles(role);
                                } catch (DataNotFoundException e) {
                                    throw new RuntimeException(e);
                                }

                                return userRepository.save(newUser);
                            });
                });

        Map<String, Object> claims = Map.of(
                "role", user.getRoles() != null ? user.getRoles().getRole() : "USER"
        );

        String token = jwtService.generateToken(user.getEmail(), claims);
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        String redirectUrl = redirectSuccess + "?token=" + token + "&refreshToken=" + refreshToken;
        response.sendRedirect(redirectUrl);
    }
}

