package com.epam.rd.autocode.assessment.appliances.specification;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class ApplianceSpecification {
    public static Specification<Appliance> hasManufacturer(List<Long> manufacturerId) {
        return (root, query, criteriaBuilder) ->
                root.get("manufacturer").get("id").in(manufacturerId);
    }

    public static Specification<Appliance> hasCategory(List<Long> categoryId) {
        return (root, query, criteriaBuilder) ->
                root.get("category").get("id").in(categoryId);
    }

    public static Specification<Appliance> hasPriceRange(Double minPrice, Double maxPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minPrice == null && maxPrice == null) {
                return null;
            }
            if (minPrice != null && maxPrice != null) {
                return criteriaBuilder.between(root.get("price"), minPrice, maxPrice);
            }
            if (minPrice != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice);
        };
    }

    public static Specification<Appliance> hasNameContaining(String searchText) {
        return (root, query, criteriaBuilder) -> {
            String searchPattern = "%" + searchText.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("name")),
                            searchPattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("model")),
                            searchPattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("description")),
                            searchPattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("characteristic")),
                            searchPattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("manufacturer").get("name")),
                            searchPattern
                    ),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("category").get("name")),
                            searchPattern
                    )
            );
        };
    }
}
