package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.Product;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("SELECT p FROM Product p ORDER BY p.category, p.name")
    List<Product> findAllProducts();

    default Map<String, List<Product>> findAllGroupedByCategory() {
        return findAllProducts().stream()
                .collect(Collectors.groupingBy(Product::getCategory));
    }

}