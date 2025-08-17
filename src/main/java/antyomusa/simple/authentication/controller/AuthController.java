package antyomusa.simple.authentication.controller;

import antyomusa.simple.authentication.dto.RefreshTokenRequest;
import antyomusa.simple.authentication.exception.DataNotFoundException;
import antyomusa.simple.authentication.exception.EmailAlreadyExistsException;
import antyomusa.simple.authentication.exception.NotActiveException;
import antyomusa.simple.authentication.exception.NotAuthorizeException;
import antyomusa.simple.authentication.response.LoginResponse;
import antyomusa.simple.authentication.response.RegisterResponse;
import antyomusa.simple.authentication.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName
    ) {
        RegisterResponse response = new RegisterResponse();
        try {
            authService.register(email, password, firstName, lastName);
            response.setSuccess(true);
            response.setMessage("Success");
            response.setErrorCode("00");
            response.setData(null);
        } catch (EmailAlreadyExistsException e) {
            response.setSuccess(false);
            response.setMessage("Email already used");
            response.setErrorCode("01");
            response.setData(null);
        } catch (DataNotFoundException e) {
            response.setSuccess(false);
            response.setMessage("Role not found");
            response.setErrorCode("02");
            response.setData(null);
        }

        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestParam("email") String email,
            @RequestParam("password") String password) {

        LoginResponse response = new LoginResponse();
        try {
            LoginResponse.LoginSession data = authService.login(email, password);
            response.setSuccess(true);
            response.setMessage("Success");
            response.setErrorCode("00");
            response.setData(data);
        } catch (NotAuthorizeException e) {
            response.setSuccess(false);
            response.setMessage("Your email or password is incorrect");
            response.setErrorCode("01");
            response.setData(null);
        } catch (NotActiveException e) {
            response.setSuccess(false);
            response.setMessage("Inactive Account");
            response.setErrorCode("02");
            response.setData(null);
        } catch (DataNotFoundException e) {
            response.setSuccess(false);
            response.setMessage("User not found");
            response.setErrorCode("03");
            response.setData(null);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestBody RefreshTokenRequest request) {
        LoginResponse response = new LoginResponse();
        try {
            var data = authService.refresh(request.getRefreshToken());
            response.setSuccess(true);
            response.setMessage("Token refreshed");
            response.setErrorCode(null);
            response.setData(data);
            return ResponseEntity.ok(response);
        } catch (NotAuthorizeException e) {
            response.setSuccess(false);
            response.setMessage("Invalid refresh token");
            response.setErrorCode("01");
            response.setData(null);
            return ResponseEntity.ok(response);
        } catch (NotActiveException e) {
            response.setSuccess(false);
            response.setMessage("Inactive Account");
            response.setErrorCode("02");
            response.setData(null);
            return ResponseEntity.ok(response);
        } catch (DataNotFoundException e) {
            response.setSuccess(false);
            response.setMessage("User not found");
            response.setErrorCode("03");
            response.setData(null);
            return ResponseEntity.ok(response);
        }
    }

}

