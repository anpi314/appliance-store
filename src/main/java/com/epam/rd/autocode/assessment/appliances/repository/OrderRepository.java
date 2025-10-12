package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.entity.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Orders, Long>  {

    List<Orders> findByClientIdOrderByIdDesc(Long clientId);

    @Query("SELECT o FROM Orders o " +
            "LEFT JOIN FETCH o.orderRows " +
            "WHERE o.id = :orderId")
    Optional<Orders> findByIdWithRows(@PathVariable Long orderId);

    List<Orders> findByStatus(OrderStatus status);

    @Query("SELECT " +
            "COUNT(o) as total, " +
            "SUM(CASE WHEN o.status = 'PROCESSING' THEN 1 ELSE 0 END) as processing, " +
            "SUM(CASE WHEN o.status = 'CONFIRMED' THEN 1 ELSE 0 END) as confirmed, " +
            "SUM(CASE WHEN o.status = 'CANCELLED' THEN 1 ELSE 0 END) as cancelled " +
            "FROM Orders o")
    Map<String, Object> getOrderStatistics();
    List<Orders> findByClientIdAndStatus(Long clientId, OrderStatus status);

    Long countByClientId(Long clientId);

    List<Orders> findAllByOrderByIdDesc();

    List<Orders> findByStatusOrderByIdDesc(OrderStatus status);
}
