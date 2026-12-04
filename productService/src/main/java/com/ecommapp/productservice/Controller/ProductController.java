package com.ecommapp.productservice.Controller;

import com.ecommapp.productservice.Dto.ApiResponse;
import com.ecommapp.productservice.Dto.product.CreateProductRequest;
import com.ecommapp.productservice.Dto.product.ProductResponse;
import com.ecommapp.productservice.Dto.product.UpdateProductRequest;
import com.ecommapp.productservice.Model.Product;
import com.ecommapp.productservice.Service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping("/admin")
    public ResponseEntity<ApiResponse<ProductResponse>> addProduct(@Valid @RequestBody
                                                                       CreateProductRequest request){
        ProductResponse added = productService.addProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Product added successfully", added));
    }

    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProductsForAdmin(
            @PageableDefault(
                    size = 5,
                    sort = "name",
                    direction = Sort.Direction.ASC) Pageable pageable
    ){

        Page<ProductResponse> products = productService.getAllProductsForAdmin(pageable);

        return ResponseEntity.ok(new ApiResponse<>(
                products.isEmpty() ? "No products found"
                        : products.getTotalElements() == 1 ? "1 product found"
                        : products.getTotalElements() + " products found", products
        ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProductsForCustomer(
            @PageableDefault(
                    size = 5,
                    sort = "name",
                    direction = Sort.Direction.ASC) Pageable pageable
    ){

        Page<ProductResponse> products = productService.getAllProductsForCustomer(pageable);

        return ResponseEntity.ok(new ApiResponse<>(
                products.isEmpty() ? "No products found"
                        : products.getTotalElements() == 1 ? "1 product found"
                        : products.getTotalElements() + " products found", products
        ));
    }

    @GetMapping("/admin/search")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProductsForAdmin(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 5, sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    ){

        Page<ProductResponse> products =
                productService.searchProductsForAdmin(name, categoryId, minPrice, maxPrice, active, pageable);

        return ResponseEntity.ok(new ApiResponse<>(
                products.isEmpty() ? "No products found"
                        : products.getTotalElements() == 1 ? "1 product found"
                        : products.getTotalElements() + " products found",
                products
        ));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProductsForCustomer(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 5, sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    ){

        Page<ProductResponse> products =
                productService.searchProductsForCustomer(name, categoryId, minPrice, maxPrice, pageable);

        return ResponseEntity.ok(new ApiResponse<>(
                products.isEmpty() ? "No products found"
                        : products.getTotalElements() == 1 ? "1 product found"
                        : products.getTotalElements() + " products found",
                products
        ));
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductByIdForAdmin(@PathVariable String id){

        ProductResponse product = productService.getProductByIdForAdmin(id);

        return ResponseEntity.ok(new ApiResponse<>("Product with ID "+ id, product));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductByIdForCustomer(@PathVariable String id){

        ProductResponse product = productService.getProductByIdForCustomer(id);

        return ResponseEntity.ok(new ApiResponse<>("Product with ID "+ id, product));
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(@PathVariable String id,
                                                                      @Valid @RequestBody UpdateProductRequest request) {

        ProductResponse updated = productService.updateProduct(id, request);

        return ResponseEntity.ok(new ApiResponse<>("Product updated successfully", updated));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable String id){

        productService.deleteProduct(id);

        return ResponseEntity.ok(new ApiResponse<>("Product deleted successfully", null));
    }

    @PatchMapping("/admin/{id}/activate")
    public ResponseEntity<ApiResponse<ProductResponse>> activateProduct(@PathVariable String id){

        ProductResponse productResponse = productService.activateProduct(id);

        return ResponseEntity.ok(new ApiResponse<>("Product activated successfully", productResponse));
    }

    @PatchMapping("/admin/{id}/deactivate")
    public ResponseEntity<ApiResponse<ProductResponse>> deactivateProduct(@PathVariable String id){

        ProductResponse productResponse = productService.deactivateProduct(id);

        return ResponseEntity.ok(new ApiResponse<>("Product deactivated successfully", productResponse));
    }
}
