package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository applianceRepository;

    @InjectMocks
    private ApplianceServiceImpl applianceService;

    private Appliance appliance1;
    private Appliance appliance2;

    @BeforeEach
    void setUp() {
        appliance1 = new Appliance();
        appliance1.setId(1L);
        appliance1.setName("Refrigerator");
        appliance1.setPrice(new BigDecimal("999.99"));
        appliance1.setStockQuantity(10);
        appliance2 = new Appliance();
        appliance2.setId(2L);
        appliance2.setName("Washing Machine");
        appliance2.setPrice(new BigDecimal("799.99"));
        appliance2.setStockQuantity(5);
    }

    @Test
    void findAll_ShouldReturnAllAppliances() {
        List<Appliance> expectedAppliances = Arrays.asList(appliance1, appliance2);
        when(applianceRepository.findAll()).thenReturn(expectedAppliances);
        List<Appliance> result = applianceService.findAll();
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(applianceRepository, times(1)).findAll();
    }

    @Test
    void findAllWithFiltersAndSort_WithNoFilters_ShouldReturnAll() {

        Page<Appliance> expectedPage = new PageImpl<>(Arrays.asList(appliance1, appliance2));
        when(applianceRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<Appliance> result = applianceService.findAllWithFiltersAndSort(
                null, null, null, null, null, null, 0, 10);
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(applianceRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void findAllWithFiltersAndSort_WithManufacturerFilter_ShouldApplyFilter() {

        List<Long> manufacturerIds = Arrays.asList(1L, 2L);
        Page<Appliance> expectedPage = new PageImpl<>(List.of(appliance1));
        when(applianceRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(expectedPage);
        Page<Appliance> result = applianceService.findAllWithFiltersAndSort(
                manufacturerIds, null, null, null, null, null, 0, 10);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(applianceRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void findAllWithFiltersAndSort_WithPriceRange_ShouldApplyFilter() {
        Page<Appliance> expectedPage = new PageImpl<>(List.of(appliance1));
        when(applianceRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(expectedPage);
        Page<Appliance> result = applianceService.findAllWithFiltersAndSort(
                null, null, 500.0, 1000.0, null, null, 0, 10);
        assertNotNull(result);
        verify(applianceRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

}
