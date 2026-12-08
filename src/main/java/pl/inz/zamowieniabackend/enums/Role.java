package pl.inz.zamowieniabackend.enums;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Role {
    ROLE_TRADER("TRADER"), ROLE_ACCOUNTANT("ACCOUNTANT"), ROLE_WAREHOUSEMAN("WAREHOUSEMAN"), ROLE_ADMIN("ADMIN");

    public final String role;
}
