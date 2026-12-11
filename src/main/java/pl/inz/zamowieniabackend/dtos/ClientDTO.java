package pl.inz.zamowieniabackend.dtos;

public record ClientDTO(
        Long id,
        String companyName,
        String email,
        String phone,
        String street,
        String buildingNumber,
        String city,
        String zipCode,
        String nip) {
}
