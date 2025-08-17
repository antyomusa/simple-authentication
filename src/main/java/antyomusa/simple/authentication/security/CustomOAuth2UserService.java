package antyomusa.simple.authentication.security;

import antyomusa.simple.authentication.model.Role;
import antyomusa.simple.authentication.model.User;
import antyomusa.simple.authentication.repository.RoleRepository;
import antyomusa.simple.authentication.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public CustomOAuth2UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId(); // e.g. "google"
        Map<String, Object> attrs = oAuth2User.getAttributes();

        String providerId = String.valueOf(attrs.getOrDefault("sub", ""));
        String email = String.valueOf(attrs.getOrDefault("email", ""));
        String firstName = String.valueOf(attrs.getOrDefault("given_name", ""));
        String lastName = String.valueOf(attrs.getOrDefault("family_name", ""));

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Email not provided by OAuth2 provider");
        }

        Optional<User> existing = userRepository.findByEmail(email);
        User user;
        if (existing.isPresent()) {
            user = existing.get();
            if (user.getProvider() == null) user.setProvider(registrationId);
            if (user.getProviderId() == null && !providerId.isBlank()) user.setProviderId(providerId);
        } else {
            Role defaultRole = roleRepository.findByRole("USER")
                    .orElseThrow(() -> new IllegalStateException("Default role USER not found"));
            user = User.builder()
                    .firstname(firstName.isBlank() ? "OAuth2" : firstName)
                    .lastname(lastName.isBlank() ? "User" : lastName)
                    .email(email)
                    .password("{noop}OAUTH2")
                    .status("Y")
                    .roles(defaultRole)
                    .provider(registrationId)
                    .providerId(providerId)
                    .build();
        }
        userRepository.save(user);

        return oAuth2User;
    }
}

