package com.ecommapp.productservice.Controller;

import com.ecommapp.productservice.Dto.ApiResponse;
import com.ecommapp.productservice.Dto.category.CategoryResponse;
import com.ecommapp.productservice.Dto.category.CreateCategoryRequest;
import com.ecommapp.productservice.Dto.category.UpdateCategoryRequest;
import com.ecommapp.productservice.Service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping("/admin")
    public ResponseEntity<ApiResponse<CategoryResponse>> addCategory(
            @Valid @RequestBody CreateCategoryRequest request){

        CategoryResponse added = categoryService.addCategory(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Category created successfully", added));
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @Valid @RequestBody UpdateCategoryRequest request,
            @PathVariable String id){

        CategoryResponse updated = categoryService.updateCategory(request, id);

        return ResponseEntity.ok(new ApiResponse<>("Category updated successfully", updated));
    }

    @PatchMapping("/admin/{id}/deactivate")
    public ResponseEntity<ApiResponse<CategoryResponse>> deactivateCategory(@PathVariable String id){
        CategoryResponse deactivated = categoryService.deactivateCategory(id);

        return ResponseEntity.ok(new ApiResponse<>("Category deactivated successfully", deactivated));
    }

    @PatchMapping("/admin/{id}/activate")
    public ResponseEntity<ApiResponse<CategoryResponse>> activateCategory(@PathVariable String id){
        CategoryResponse activated = categoryService.activateCategory(id);

        return ResponseEntity.ok(new ApiResponse<>("Category activated successfully", activated));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable String id){
        categoryService.deleteCategory(id);

        return ResponseEntity.ok(new ApiResponse<>("Category deleted successfully", null));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories(){
        List<CategoryResponse> categories = categoryService.getAllCategories();

        return ResponseEntity.ok(new ApiResponse<>(
                categories.isEmpty() ? "No categories found"
                        : categories.size() == 1 ? "1 category found"
                        : categories.size() + " categories found",
                categories
        ));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> searchCategories(@RequestParam String keyword){
        List<CategoryResponse> categories = categoryService.searchCategories(keyword);

        return ResponseEntity.ok(new ApiResponse<>(
                categories.isEmpty() ? "No categories found with keyword "+keyword
                        : categories.size() == 1 ? "1 category found"
                        : categories.size() + " categories found",
                categories
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable String id){
        CategoryResponse categoryResponse = categoryService.getCategoryById(id);

        return ResponseEntity.ok(new ApiResponse<>("Category found with ID : "+id, categoryResponse));
    }
}
