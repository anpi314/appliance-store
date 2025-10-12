package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    void deleteByClientIdAndApplianceId(Long clientId, Long applianceId);

    void deleteByClientId(Long clientId);

    @Query("SELECT ci FROM CartItem ci " +
            "JOIN FETCH ci.appliance " +
            "WHERE ci.client.id = :clientId AND ci.appliance.id = :applianceId")
    Optional<CartItem> findByClientIdAndApplianceId(
            @Param("clientId") Long clientId,
            @Param("applianceId") Long applianceId);
    Long countByClientId(Long clientId);

    @Query("SELECT ci FROM CartItem ci " +
            "JOIN FETCH ci.appliance a " +
            "LEFT JOIN FETCH a.category " +
            "LEFT JOIN FETCH a.manufacturer " +
            "WHERE ci.client.id = :clientId")
    List<CartItem> findByClientId(@Param("clientId") Long clientId);

    @Query("SELECT SUM(ci.quantity) FROM CartItem ci WHERE ci.client.id = :clientId")
    Integer getTotalQuantityByClientId(Long clientId);



}
