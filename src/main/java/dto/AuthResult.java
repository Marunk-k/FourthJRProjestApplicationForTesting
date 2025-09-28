package dto;

import lombok.Getter;
import enums.Status;

@Getter
public class AuthResult {

    private final Status status;

    public AuthResult(Status status) {
        this.status = status;
    }

}