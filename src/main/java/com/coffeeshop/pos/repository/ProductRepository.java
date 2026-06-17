package com.coffeeshop.pos.repository;

import com.coffeeshop.pos.entity.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrueOrderByNameAsc();

    List<Product> findByCategoryIdAndActiveTrueOrderByNameAsc(Long categoryId);

    boolean existsByCategoryIdAndActiveTrue(Long categoryId);

    @Query("""
            select p from Product p
            where p.active = true
              and (:keyword is null or lower(p.name) like lower(concat('%', :keyword, '%')))
              and (:categoryId is null or p.category.id = :categoryId)
            order by p.name asc
            """)
    List<Product> searchActive(@Param("keyword") String keyword, @Param("categoryId") Long categoryId);
}
