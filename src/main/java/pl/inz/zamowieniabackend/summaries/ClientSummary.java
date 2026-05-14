package pl.inz.zamowieniabackend.summaries;

public interface ClientSummary {
    Long getId();
    String getCompanyName();
    String getEmail();
    String getPhone();
    String getStreet();
    String getBuildingNumber();
    String getCity();
    String getZipCode();
    String getNip();
}
