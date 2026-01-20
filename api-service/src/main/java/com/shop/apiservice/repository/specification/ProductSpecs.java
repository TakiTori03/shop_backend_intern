package com.shop.apiservice.repository.specification;

import com.shop.shopcommon.entity.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProductSpecs {

    public static Specification<Product> build(String filter, String search, boolean saleable, String sortKeyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            //luon lay san pham dang trang thai kinh doanh
            predicates.add(cb.equal(root.get("status"), 1));

            //  Tự parse Filter (Format: category:phone,brand:apple)
            if (filter != null && !filter.isBlank()) {
                for (String part : filter.split(",")) {
                    String[] kv = part.split(":");
                    if (kv.length == 2) predicates.add(cb.equal(root.get(kv[0]), kv[1]));
                }
            }

            // Search (LIKE)
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern)
                ));
            }

            // Saleable (Tồn kho > 0)
            if (saleable) predicates.add(cb.greaterThan(root.get("productStock"), 0));

            // Xử lý ORDER BY đặc biệt (RANDOM)
            if ("random".equals(sortKeyword)) {
                query.orderBy(cb.asc(cb.function("RAND", Double.class)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
