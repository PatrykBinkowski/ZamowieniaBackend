package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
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
    private boolean isActive = true;

    @OneToMany(mappedBy = "client", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<OrderRecord> orderRecordList;
}
