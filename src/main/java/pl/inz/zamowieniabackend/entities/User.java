package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private boolean temporaryPassword;

    @Enumerated(EnumType.STRING)
    private Role role;

    public enum Role {
        ROLE_TRADER, ROLE_ACCOUNTANT, ROLE_WAREHOUSEMAN, ROLE_ADMIN
    }
}
