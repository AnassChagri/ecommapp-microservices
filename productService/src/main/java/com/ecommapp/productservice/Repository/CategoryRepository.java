package com.ecommapp.productservice.Repository;

import com.ecommapp.productservice.Model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CategoryRepository extends MongoRepository<Category, String> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, String id);
    List<Category> findByNameContainingIgnoreCase(String keyword);
    List<Category> findAllByOrderByNameAsc();
}
