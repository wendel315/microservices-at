package com.assessment.product.repository;

import com.assessment.product.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    private Product activeProduct;
    private Product inactiveProduct;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();

        activeProduct = Product.builder()
                .name("Active Product")
                .description("Active Description")
                .price(new BigDecimal("99.99"))
                .stockQuantity(100)
                .category("Electronics")
                .active(true)
                .build();

        inactiveProduct = Product.builder()
                .name("Inactive Product")
                .description("Inactive Description")
                .price(new BigDecimal("49.99"))
                .stockQuantity(50)
                .category("Electronics")
                .active(false)
                .build();

        productRepository.save(activeProduct);
        productRepository.save(inactiveProduct);
    }

    @Test
    void findByActiveTrue_ShouldReturnOnlyActiveProducts() {
        List<Product> result = productRepository.findByActiveTrue();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getActive());
        assertEquals("Active Product", result.get(0).getName());
    }

    @Test
    void findByCategoryAndActiveTrue_ShouldReturnActiveProductsInCategory() {
        List<Product> result = productRepository.findByCategoryAndActiveTrue("Electronics");

        assertEquals(1, result.size());
        assertEquals("Electronics", result.get(0).getCategory());
        assertTrue(result.get(0).getActive());
    }

    @Test
    void findByCategoryAndActiveTrue_WhenCategoryNotExists_ShouldReturnEmptyList() {
        List<Product> result = productRepository.findByCategoryAndActiveTrue("NonExistent");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByNameContainingIgnoreCaseAndActiveTrue_ShouldReturnMatchingActiveProducts() {
        List<Product> result = productRepository.findByNameContainingIgnoreCaseAndActiveTrue("active");

        assertEquals(1, result.size());
        assertEquals("Active Product", result.get(0).getName());
    }

    @Test
    void findByNameContainingIgnoreCaseAndActiveTrue_WhenNoMatch_ShouldReturnEmptyList() {
        List<Product> result = productRepository.findByNameContainingIgnoreCaseAndActiveTrue("xyz");

        assertTrue(result.isEmpty());
    }

    @Test
    void save_ShouldSetCreatedAtAndUpdatedAt() {
        Product newProduct = Product.builder()
                .name("New Product")
                .description("New Description")
                .price(new BigDecimal("29.99"))
                .stockQuantity(25)
                .category("Books")
                .active(true)
                .build();

        Product savedProduct = productRepository.save(newProduct);

        assertNotNull(savedProduct.getId());
        assertNotNull(savedProduct.getCreatedAt());
        assertNotNull(savedProduct.getUpdatedAt());
    }
}
