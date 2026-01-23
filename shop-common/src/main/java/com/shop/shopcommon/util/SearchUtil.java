package com.shop.shopcommon.util;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class SearchUtil {
    public static <T> Specification<T> parse(String search, List<String> searchFields) {
        return (root, query, cb) -> {
            // Kiểm tra đầu vào
            if (search == null || search.isBlank() || searchFields == null || searchFields.isEmpty()) {
                return cb.conjunction();
            }

            // Chuẩn hóa từ khóa tìm kiếm
            String pattern = "%" + search.trim().toLowerCase() + "%";

            // Tạo danh sách các Predicate với toán tử LIKE cho từng field
            // Logic: field1 LIKE %pattern% OR field2 LIKE %pattern% ...
            List<Predicate> predicates = searchFields.stream()
                    .map(field -> cb.like(cb.lower(root.get(field).as(String.class)), pattern))
                    .toList();

            // Kết hợp tất cả bằng toán tử OR
            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}
