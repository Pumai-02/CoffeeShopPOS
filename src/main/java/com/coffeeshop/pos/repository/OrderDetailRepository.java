package com.coffeeshop.pos.repository;

import com.coffeeshop.pos.entity.OrderDetail;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    @Query("""
            select od.productName, sum(od.quantity), sum(od.lineTotal)
            from OrderDetail od
            where od.order.orderDate between :start and :end
            group by od.productName
            order by sum(od.quantity) desc
            """)
    List<Object[]> bestSellingProducts(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
