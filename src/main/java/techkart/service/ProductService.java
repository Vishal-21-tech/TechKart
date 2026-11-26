package techkart.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import techkart.entity.Product;
import techkart.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // =========================================================
    // CREATE PRODUCT
    // =========================================================

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }


    // =========================================================
    // GET ALL PRODUCTS
    // =========================================================

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }


    // =========================================================
    // GET PRODUCT BY ID
    // =========================================================

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElse(null);
    }


    // =========================================================
    // DELETE PRODUCT
    // =========================================================

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }


    // =========================================================
    // SEARCH + FILTER + PAGINATION
    // =========================================================

    public Page<Product> searchProducts(
            String name,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by(sortDirection, sortBy)
                );

        // Name + Category + Price Range
        if (name != null && !name.isBlank()
                && category != null && !category.isBlank()
                && minPrice != null && maxPrice != null) {

            return productRepository
                    .findByNameContainingIgnoreCaseAndCategoryIgnoreCaseAndPriceBetween(
                            name,
                            category,
                            minPrice,
                            maxPrice,
                            pageable
                    );
        }

        // Price range only
        if (minPrice != null && maxPrice != null) {
            return productRepository.findByPriceBetween(
                    minPrice,
                    maxPrice,
                    pageable
            );
        }

        // Minimum price only
        if (minPrice != null) {
            return productRepository.findByPriceGreaterThanEqual(
                    minPrice,
                    pageable
            );
        }

        // Maximum price only
        if (maxPrice != null) {
            return productRepository.findByPriceLessThanEqual(
                    maxPrice,
                    pageable
            );
        }

        // Name + Category
        if (name != null && !name.isBlank()
                && category != null && !category.isBlank()) {

            return productRepository
                    .findByNameContainingIgnoreCaseAndCategoryIgnoreCase(
                            name,
                            category,
                            pageable
                    );
        }

        // Name only
        if (name != null && !name.isBlank()) {
            return productRepository
                    .findByNameContainingIgnoreCase(
                            name,
                            pageable
                    );
        }

        // Category only
        if (category != null && !category.isBlank()) {
            return productRepository
                    .findByCategoryIgnoreCase(
                            category,
                            pageable
                    );
        }

        return productRepository.findAll(pageable);
    }
    // =========================================================
// UPDATE PRODUCT
// =========================================================

    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found with id: " + id)
                );

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStock(updatedProduct.getStock());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setImageUrl(updatedProduct.getImageUrl());

        return productRepository.save(existingProduct);
    }
}