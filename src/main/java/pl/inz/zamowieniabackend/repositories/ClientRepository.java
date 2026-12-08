package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.summaries.ClientSummary;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    @Query("SELECT c FROM Client c WHERE c.isActive = true")
    List<Client> findAll();

    @Query("SELECT c FROM Client c WHERE c.id = :id AND c.isActive = true")
    Optional<Client> findById(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN TRUE ELSE FALSE END FROM Client c WHERE c.id = :id AND c.isActive = true")
    boolean existsById(@Param("id") Long id);

    @Query("SELECT c FROM Client c WHERE c.isActive = true")
    List<ClientSummary> findAllProjectedBy();

    @Query("SELECT DISTINCT c FROM Client c JOIN OrderRecord or ON c.id = or.client.id WHERE c.id IN :ids")
    List<Client> findClientsWithOrderRecords(List<Long> ids);

    Long removeById(Long id);
}