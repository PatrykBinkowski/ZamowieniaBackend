package pl.inz.zamowieniabackend.requests;

import lombok.Data;
import pl.inz.zamowieniabackend.enums.Role;

@Data
public class SignupRequest {
    private String username;
    private String password;
    private Role role;
}
