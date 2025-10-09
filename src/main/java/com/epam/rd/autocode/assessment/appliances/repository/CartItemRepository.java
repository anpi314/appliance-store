package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByClientId(Long clientId);

    void deleteByClientIdAndApplianceId(Long clientId, Long applianceId);

    void deleteByClientId(Long clientId);

    Optional<CartItem> findByClientIdAndApplianceId(Long clientId, Long applianceId);

    Long countByClientId(Long clientId);

    @Query("SELECT SUM(ci.quantity) FROM CartItem ci WHERE ci.client.id = :clientId")
    Integer getTotalQuantityByClientId(Long clientId);

}
