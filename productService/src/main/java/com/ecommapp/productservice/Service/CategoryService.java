package com.ecommapp.productservice.Service;

import com.ecommapp.productservice.Dto.category.CategoryResponse;
import com.ecommapp.productservice.Dto.category.CreateCategoryRequest;
import com.ecommapp.productservice.Dto.category.UpdateCategoryRequest;
import com.ecommapp.productservice.Model.Category;
import com.ecommapp.productservice.Repository.CategoryRepository;
import com.ecommapp.productservice.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryResponse addCategory(CreateCategoryRequest request){
        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A category with this name already exists");

        Category category = new Category();
        category.setName(name);
        category.setActive(true);
        category.setCreatedAt(Instant.now());
        category.setUpdatedAt(Instant.now());

        return mapToResponse(categoryRepository.save(category));
    }

    public CategoryResponse updateCategory(UpdateCategoryRequest request, String id){
        Category category = findCategoryById(id);
        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another category with this name already exists");

        category.setName(name);
        category.setUpdatedAt(Instant.now());

        return mapToResponse(categoryRepository.save(category));
    }

    public void deleteCategory(String id){
        Category category = findCategoryById(id);

        if (productRepository.existsByCategoryId(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete this category because products are associated with it");

        categoryRepository.delete(category);
    }

    public CategoryResponse deactivateCategory(String id){
        Category category = findCategoryById(id);

        if (!category.isActive())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is already inactive");
        else {
            category.setActive(false);
            category.setUpdatedAt(Instant.now());
            category = categoryRepository.save(category);
        }

        return mapToResponse(category);
    }

    public CategoryResponse activateCategory(String id){
        Category category = findCategoryById(id);

        if (category.isActive())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is already active");
        else {
            category.setActive(true);
            category.setUpdatedAt(Instant.now());
            category = categoryRepository.save(category);
        }

        return mapToResponse(category);
    }

    public List<CategoryResponse> getAllCategories(){
        return categoryRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CategoryResponse getCategoryById(String id){
        Category category = findCategoryById(id);

        return mapToResponse(category);
    }

    public List<CategoryResponse> searchCategories(String keyword){
        if (keyword == null || keyword.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a keyword");

        return categoryRepository.findByNameContainingIgnoreCase(keyword.trim())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Category findCategoryById(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found with ID : " +id));
    }

    private CategoryResponse mapToResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
