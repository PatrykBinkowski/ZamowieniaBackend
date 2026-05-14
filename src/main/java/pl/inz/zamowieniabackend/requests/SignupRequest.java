package pl.inz.zamowieniabackend.requests;

import lombok.Data;
import pl.inz.zamowieniabackend.entities.User;

@Data
public class SignupRequest {
    private String username;
    private String password;
    private User.Role role;
}
