package antyomusa.simple.authentication.response;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class BaseResponse {
    private boolean success;
    private String errorCode;
    private String message;
}

