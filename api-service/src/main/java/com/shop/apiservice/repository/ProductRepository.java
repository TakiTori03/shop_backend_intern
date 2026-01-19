package com.shop.apiservice.repository;

import com.shop.apiservice.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.util.StringUtils;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

//    default Page<Product> findByParams(String filter,
//                                       String sort,
//                                       String search,
//                                       boolean saleable,
//                                       boolean newable,
//                                       Pageable pageable) {
//        //loc tat ca san pham co status = 1
//        Specification<Product> spec = Specification.where((root, query, cb) -> cb.equal(root.get("status"), 1));
//
//        //loc theo filter
//        if (StringUtils.hasText(filter)) {
//            String[] parts = filter.split(":"); // Tách key và value
//            if (parts.length == 2) {
//                spec = spec.and((root, query, cb) -> cb.equal(root.get(parts[0]), parts[1]));
//            }
//        }
//
//        //loc theo search name, slug
//        if (StringUtils.hasText(search)) {
//            String pattern = "%" + search.toLowerCase() + "%";
//            spec = spec.and((root, query, cb) -> cb.or(
//                    cb.like(cb.lower(root.get("name")), pattern),
//                    cb.like(cb.lower(root.get("slug")), pattern)
//            ));
//        }
//
//        //loc theo saleable
//        if (saleable) {
//            spec = spec.and((root, query, cb) -> cb.greaterThan(root.get("productStock"), 0));
//        }
//
//        //loc theo newable
//
//        Page<Product> productPage = productRepository.findAll(spec, pageable);
//    }

}
