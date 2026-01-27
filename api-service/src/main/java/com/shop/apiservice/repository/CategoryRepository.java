package com.shop.apiservice.repository;

import com.shop.shopcommon.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface CategoryRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {


    List<Category> findAll();

    Set<Category> findAllByNameIn(Collection<String> names);


}
