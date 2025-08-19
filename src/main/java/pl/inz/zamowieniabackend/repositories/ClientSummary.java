package pl.inz.zamowieniabackend.repositories;

public interface ClientSummary {
    Long getId();
    String getCompanyName();
    String getEmail();
    String getPhone();
    String getStreet();
    String getStreetNumber();
    String getCity();
    String getZipCode();
    String getNip();
}
