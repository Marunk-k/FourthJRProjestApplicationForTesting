package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import enums.Status;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
public class AuthResult {

    private final Status status;

}