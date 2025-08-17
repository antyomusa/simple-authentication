package antyomusa.simple.authentication.service;

import antyomusa.simple.authentication.exception.DataNotFoundException;
import antyomusa.simple.authentication.exception.EmailAlreadyExistsException;
import antyomusa.simple.authentication.exception.NotActiveException;
import antyomusa.simple.authentication.exception.NotAuthorizeException;
import antyomusa.simple.authentication.model.Role;
import antyomusa.simple.authentication.model.User;
import antyomusa.simple.authentication.repository.RoleRepository;
import antyomusa.simple.authentication.repository.UserRepository;
import antyomusa.simple.authentication.response.LoginResponse.*;
import antyomusa.simple.authentication.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.jwtService = jwtService;
    }

    public void register(String email, String password, String firstName, String lastName) throws EmailAlreadyExistsException, DataNotFoundException {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()){
            throw new EmailAlreadyExistsException();
        }

        String encodedPassword = passwordEncoder.encode(password);
        User user = new User();
        user.setFirstname(firstName);
        user.setLastname(lastName);
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setStatus("Y");
        Role role = roleRepository.findById(1L).orElseThrow(DataNotFoundException::new);
        user.setRoles(role);
        userRepository.save(user);
    }

    public LoginSession login(String email, String password)
            throws DataNotFoundException, NotAuthorizeException, NotActiveException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(DataNotFoundException::new);

        if (!"Y".equalsIgnoreCase(user.getStatus())) {
            throw new NotActiveException();
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new NotAuthorizeException();
        }

        // Claims optional: misal role
        Map<String, Object> claims = Map.of(
                "role", user.getRoles() != null ? user.getRoles().getRole() : "USER"
        );

        String token = jwtService.generateToken(user.getEmail(), claims);
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        LoginSession data = new LoginSession();
        data.setUserId(user.getId());
        data.setEmail(user.getEmail());
        data.setFirstName(user.getFirstname());
        data.setLastName(user.getLastname());
        data.setToken(token);
        data.setRefreshToken(refreshToken);
        return data;
    }

    public LoginSession refresh(String refreshToken)
            throws NotAuthorizeException, DataNotFoundException, NotActiveException {

        String email;
        try {
            email = jwtService.extractSubject(refreshToken);
        } catch (Exception e) {
            throw new NotAuthorizeException(); // refresh token invalid
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(DataNotFoundException::new);

        if (!"Y".equalsIgnoreCase(user.getStatus())) {
            throw new NotActiveException();
        }

        if (!jwtService.isTokenValid(refreshToken, email)) {
            throw new NotAuthorizeException();
        }

        // Buat access token baru. Kamu bisa ROTATE refresh token juga kalau mau.
        Map<String, Object> claims = Map.of(
                "role", user.getRoles() != null ? user.getRoles().getRole() : "USER"
        );
        String newAccessToken = jwtService.generateToken(email, claims);
        // Opsi: rotate refresh
        String newRefreshToken = jwtService.generateRefreshToken(email);

        LoginSession data = new LoginSession();
        data.setUserId(user.getId());
        data.setEmail(user.getEmail());
        data.setFirstName(user.getFirstname());
        data.setLastName(user.getLastname());
        data.setToken(newAccessToken);
        data.setRefreshToken(newRefreshToken);
        return data;
    }
}

