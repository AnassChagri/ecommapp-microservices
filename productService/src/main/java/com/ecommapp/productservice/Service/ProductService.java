package com.ecommapp.productservice.Service;

import com.ecommapp.productservice.Dto.product.CreateProductRequest;
import com.ecommapp.productservice.Dto.product.ProductResponse;
import com.ecommapp.productservice.Dto.product.UpdateProductRequest;
import com.ecommapp.productservice.Model.Category;
import com.ecommapp.productservice.Model.Product;
import com.ecommapp.productservice.Repository.CategoryRepository;
import com.ecommapp.productservice.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final MongoTemplate mongoTemplate;

    private static final int MAX_PAGE_SIZE = 10;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "price");

    public ProductResponse addProduct(CreateProductRequest request){
        Category category = findActiveCategory(request.categoryId());
        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategoryId(category.getId());
        product.setImageUrl(request.imageUrl());
        product.setActive(true);
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());

        return mapToResponse(productRepository.save(product));
    }

    public ProductResponse updateProduct(String id, UpdateProductRequest request){
        Product product = findProductById(id);

        if (!Objects.equals(product.getCategoryId(), request.categoryId())){
            Category category = findActiveCategory(request.categoryId());
            product.setCategoryId(category.getId());
        }

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategoryId(request.categoryId());
        product.setImageUrl(request.imageUrl());
        product.setUpdatedAt(Instant.now());

        return mapToResponse(productRepository.save(product));
    }

    public void deleteProduct(String id){
        Product product = findProductById(id);

        productRepository.deleteById(id);
    }

    public ProductResponse activateProduct(String id){
        Product product = findProductById(id);

        if (product.isActive())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product is already active");
        else {
            product.setActive(true);
            product.setUpdatedAt(Instant.now());
            product = productRepository.save(product);
        }

        return mapToResponse(product);
    }

    public ProductResponse deactivateProduct(String id){
        Product product = findProductById(id);

        if (!product.isActive())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product is already inactive");
        else {
            product.setActive(false);
            product.setUpdatedAt(Instant.now());
            product = productRepository.save(product);
        }

        return mapToResponse(product);
    }

    public Page<ProductResponse> getAllProductsForCustomer(Pageable pageable){

        if (pageable.getPageSize() > 10)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page size cannot exceed 10");

        return productRepository.findAllByActiveTrue(pageable)
                .map(this::mapToResponse);
    }

    public Page<ProductResponse> getAllProductsForAdmin(Pageable pageable){

        if (pageable.getPageSize() > 10)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page size cannot exceed 10");

        return productRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    public ProductResponse getProductByIdForCustomer(String id){
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID : " +id));

        return mapToResponse(product);
    }

    public ProductResponse getProductByIdForAdmin(String id){
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID : " +id));

        return mapToResponse(product);
    }

    public Page<ProductResponse> searchProductsForCustomer(String name,
                                                           String categoryId,
                                                           BigDecimal minPrice,
                                                           BigDecimal maxPrice,
                                                           Pageable pageable){

        return searchProducts(name, categoryId, minPrice, maxPrice, true, pageable);
    }

    public Page<ProductResponse> searchProductsForAdmin(String name,
                                                        String categoryId,
                                                        BigDecimal minPrice,
                                                        BigDecimal maxPrice,
                                                        Boolean active,
                                                        Pageable pageable){

        return searchProducts(name, categoryId, minPrice, maxPrice, active, pageable);
    }

    private Page<ProductResponse> searchProducts(String name,
                                                String categoryId,
                                                BigDecimal minPrice,
                                                BigDecimal maxPrice,
                                                Boolean active,
                                                Pageable pageable){

        validateSearchParameters(minPrice, maxPrice, pageable);

        List<Criteria> filters = new ArrayList<>();

        if (active != null)
            filters.add(Criteria.where("active").is(active));

        if (name != null && !name.isBlank())
            filters.add(Criteria.where("name").regex(Pattern.quote(name.trim()), "i"));

        if (categoryId != null && !categoryId.isBlank())
            filters.add(Criteria.where("categoryId").is(categoryId.trim()));


        if (minPrice != null || maxPrice != null){
            Criteria priceCriteria = Criteria.where("price");

            if (minPrice != null)
                priceCriteria.gte(minPrice);

            if (maxPrice != null)
                priceCriteria.lte(maxPrice);

            filters.add(priceCriteria);
        }

        Query query = new Query();

        if (!filters.isEmpty())
            query.addCriteria(new Criteria().andOperator(filters));

        long totalProducts = mongoTemplate.count(query, Product.class);

        query.with(pageable);

        List<Product> products = mongoTemplate.find(query, Product.class);

        Page<Product> productPage = new PageImpl<>(products, pageable, totalProducts);

        return productPage.map(this::mapToResponse);
    }

    private Product findProductById(String id){
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID : "+ id));
    }

    private Category findActiveCategory(String categoryId){
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found with ID : "+categoryId));

        if (!category.isActive())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "This category is inactive and cannot be assigned to a product");

        return category;
    }

    private void validateSearchParameters(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable){

        if (minPrice != null && minPrice.signum() < 0 || maxPrice != null && maxPrice.signum() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum price should be 0 or greater and maximum price should be more than 0");

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum price cannot be greater than maximum price");

        validatePageable(pageable);
    }

    private void validatePageable(Pageable pageable){
        if (pageable.getPageSize() > MAX_PAGE_SIZE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Page size cannot exceed "+ MAX_PAGE_SIZE);

        boolean invalidSort = pageable.getSort()
                .stream()
                .anyMatch(order -> !ALLOWED_SORT_FIELDS.contains(order.getProperty()));

        if (invalidSort)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sorting field");
    }

    private ProductResponse mapToResponse(Product product) {
        Category category = categoryRepository.findById(product.getCategoryId())
                .orElseThrow(() -> new IllegalStateException("Category associated with product does not exist"));

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                category.getId(),
                category.getName(),
                category.isActive(),
                product.getImageUrl(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
