package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.entity.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Orders, Long>  {

    List<Orders> findByClientIdOrderByIdDesc(Long clientId);

    @Query("SELECT o FROM Orders o " +
            "LEFT JOIN FETCH o.orderRows " +
            "WHERE o.id = :orderId")
    Optional<Orders> findByIdWithRows(@PathVariable Long orderId);

    List<Orders> findByStatus(OrderStatus status);

    List<Orders> findByClientIdAndStatus(Long clientId, OrderStatus status);

    Long countByClientId(Long clientId);

    List<Orders> findAllByOrderByIdDesc();

    List<Orders> findByStatusOrderByIdDesc(OrderStatus status);
}
