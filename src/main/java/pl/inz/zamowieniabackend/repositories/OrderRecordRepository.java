package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.OrderRecord;

@Repository
public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {
}