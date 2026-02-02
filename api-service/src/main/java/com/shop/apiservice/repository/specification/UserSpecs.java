package com.shop.apiservice.repository.specification;

import com.shop.shopcommon.entity.User;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;


public class UserSpecs {
    public static Specification<User> buildSpec(String filter, String search, Integer status, Boolean showDeleted) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (showDeleted != null && !showDeleted) {
                predicates.add(cb.equal(root.get("isDeleted"), false));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            applySearchAndFilter(filter, search, root, cb, predicates);
            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void applySearchAndFilter(String filter, String search, Root<User> root, CriteriaBuilder cb, List<jakarta.persistence.criteria.Predicate> predicates) {
        // Search:
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern),
                    cb.like(cb.lower(root.get("phoneNumber")), pattern)
            ));
        }
        // Filter:
        if (filter != null && !filter.isBlank()) {
            for (String part : filter.split(",")) {
                String[] kv = part.split(":");
                if (kv.length == 2) {
                    String key = kv[0].trim();
                    String value = kv[1].trim();
                    switch (key) {
                        case "role" -> predicates.add(cb.equal(root.join("role", JoinType.INNER).get("name"), value));
                        default -> predicates.add(cb.equal(root.get(key), value));
                    }
                }
            }
        }
    }
}
