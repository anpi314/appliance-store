package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.entity.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplianceRepository extends JpaRepository<Appliance, Long>, JpaSpecificationExecutor<Appliance> {
    List<Appliance> findAllByOrderByNameAsc();

    List<Appliance> findAllByOrderByNameDesc();

    List<Appliance> findAllByOrderByPriceAsc();

    List<Appliance> findAllByManufacturer(Manufacturer manufacturer);

    List<Appliance> findAllByOrderByPriceDesc();

    List<Appliance> findAllByOrderByStockQuantityAsc();

    List<Appliance> findAllByOrderByStockQuantityDesc();

    boolean existsByModel(String model);


    boolean existsByModelAndIdNot(String model, Long id);

    void deleteById(Long id);
}
