package antyomusa.simple.authentication.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse extends BaseResponse {
    private LoginSession data;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LoginSession {
        private Long userId;
        private String email;
        private String firstName;
        private String lastName;
        private String token;         // NEW
        private String refreshToken;  // NEW
    }
}

