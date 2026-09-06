package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.*;
import pl.inz.zamowieniabackend.enums.Role;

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
}
