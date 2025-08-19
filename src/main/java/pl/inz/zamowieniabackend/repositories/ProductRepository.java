package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}