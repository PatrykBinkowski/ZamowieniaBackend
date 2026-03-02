package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Entity
@Data
@ToString(exclude = {"orderRecordList"})
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String email;
    private String phone;
    private String street;
    private String buildingNumber;
    private String city;
    private String zipCode;
    private String nip;

    @OneToMany(mappedBy = "client", fetch = FetchType.EAGER)
    private List<OrderRecord> orderRecordList;
}
