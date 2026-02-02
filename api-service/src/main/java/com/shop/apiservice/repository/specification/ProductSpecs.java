package com.shop.apiservice.repository.specification;

import com.shop.shopcommon.entity.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecs {

//    public static Specification<Product> build(String filter, String search, boolean saleable, String sortKeyword) {
//        return (root, query, cb) -> {
//            List<Predicate> predicates = new ArrayList<>();
//
//            //chi lay nhung product chua bi soft deleted
//            predicates.add(cb.equal(root.get("isDeleted"), false));
//
//            //  Xu ly Filter (Format: categories:phone, ; brand:apple)
//            if (filter != null && !filter.isBlank()) {
//                for (String part : filter.split(";")) {
//                    String[] kv = part.split(":");
//                    if (kv.length == 2) {
//                        String key = kv[0];
//                        String value = kv[1];
//
//                        switch (key) {
//                            case "categories":
//                                // Join với bảng Category
//                                Join<Product, Category> categoryJoin = root.join("categories", JoinType.INNER);
//                                // Lọc theo field 'name' của Category
//                                predicates.add(cb.equal(categoryJoin.get("name"), value));
//                                break;
//
//                            case "brand":
//                                // Lọc theo field 'name' của Brand
//                                predicates.add(cb.equal(root.join("brand").get("name"), value));
//                                break;
//
//                            default:
//                                predicates.add(cb.equal(root.get(key), value));
//                                break;
//                        }
//                    }
//                }
//            }
//
//            // Search theo ten san pham, sku
//            if (search != null && !search.isBlank()) {
//                String pattern = "%" + search.toLowerCase() + "%";
//                predicates.add(cb.like(cb.lower(root.get("name")), pattern));
//                predicates.add(cb.like(cb.lower(root.get("sku")), pattern));
//            }
//
//            // Saleable (Tồn kho > 0)
//            if (saleable) predicates.add(cb.greaterThan(root.get("productStock"), 0));
//
//            // Xử lý ORDER BY theo Random
//            if ("random".equals(sortKeyword)) {
//                query.orderBy(cb.asc(cb.function("RAND", Double.class)));
//            }
//
//            //Loai bo ban ghi trung lap khi joint
//            query.distinct(true);
//            return cb.and(predicates.toArray(new Predicate[0]));
//        };
//    }

    public static Specification<Product> buildClientSpec(String filter, String search, Boolean saleable, Boolean newable) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("isDeleted"), false)); //chi san pham chua softdelete
            predicates.add(cb.equal(root.get("status"), 1)); // Chỉ san pham dang ban

            if (newable != null && newable) {
                //hardcode san pham moi nhat duoc tao trong 7 ngay
                Instant limitTime = Instant.now().minus(7, ChronoUnit.DAYS);
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), limitTime));
            }

            //hien tai saleable nghia la con hang
            if (saleable != null && saleable) predicates.add(cb.greaterThan(root.get("productStock"), 0));

            applySearchAndFilter(filter, search, root, cb, predicates);

            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Product> buildAdminSpec(String filter, String search, Integer status, Boolean showDeleted) {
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

    //dung chung cho search & filter
    private static void applySearchAndFilter(String filter, String search, Root<Product> root, CriteriaBuilder cb, List<Predicate> predicates) {
        // Search: theo field name, sku
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("sku")), pattern)
            ));
        }

        // Filter: theo categories , brand (theo name) hoac theo cac field khac
        if (filter != null && !filter.isBlank()) {
            for (String part : filter.split(";")) {
                String[] kv = part.split(":");
                if (kv.length == 2) {
                    String key = kv[0].trim();
                    String value = kv[1].trim();
                    switch (key) {
                        case "categories" -> {
                            for (String category : value.split(",")) {
                                predicates.add(cb.equal(root.join("categories", JoinType.INNER).get("name"), category.trim()));
                            }
                        }
                        case "brand" -> predicates.add(cb.equal(root.join("brand", JoinType.INNER).get("name"), value));
                        case "minPrice" ->
                                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), Long.valueOf(value)));
                        case "maxPrice" -> predicates.add(cb.lessThanOrEqualTo(root.get("price"), Long.valueOf(value)));
                        default -> predicates.add(cb.equal(root.get(key), value));
                    }
                }
            }
        }
    }
}
