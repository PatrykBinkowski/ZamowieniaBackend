package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.summaries.ClientSummary;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    List<ClientSummary> findAllProjectedBy();

    @Transactional
    @Modifying
    @Query("update Client c set c.companyName = ?1, c.email = ?2 where c.id = ?3")
    void updateCompanyNameAndEmailById(String companyName, String email, Long id);

    @Query("SELECT DISTINCT c FROM Client c JOIN OrderRecord or ON c.id = or.client.id WHERE c.id IN :ids")
    List<Client> findClientsWithOrderRecords(List<Long> ids);

    Long removeById(Long id);
}