package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByClientId(Long clientId);

    void deleteByClientIdAndApplianceId(Long clientId, Long applianceId);

    void deleteByClientId(Long clientId);

    Optional<CartItem> findByClientIdAndApplianceId(Long clientId, Long applianceId);

    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM CartItem c WHERE c.client.id = :clientId")
    Integer getTotalQuantityByClientId(@Param("clientId") Long clientId);
}
