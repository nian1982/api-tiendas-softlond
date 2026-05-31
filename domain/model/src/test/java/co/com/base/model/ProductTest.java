package co.com.base.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

class ProductTest {

    @Test
    @DisplayName("Should create product record successfully")
    void productRecord_ShouldCreate_WhenDataIsValid() {
        Product product = new Product("123", "Test Product", "Box", "Description", new BigDecimal("320.00"), 10, "1", "2", null, true);
        
        assertNotNull(product);
        assertEquals("123", product.id());
        assertEquals("Test Product", product.name());
        assertEquals("Box", product.presentation());
        assertEquals("Description", product.desciption());
        assertEquals(new BigDecimal("320.00"), product.price());
        assertEquals("1", product.brandId());
        assertEquals("2", product.categoryId());
    }

    @Test
    @DisplayName("Should allow null values since it's a record")
    void productRecord_ShouldAllowNullValues() {
        Product product = new Product(null, null, null, null, null, null, null, null, null, true);
        
        assertNull(product.id());
        assertNull(product.name());
        assertNull(product.presentation());
        assertNull(product.desciption());
        assertNull(product.price());
        assertNull(product.brandId());
        assertNull(product.categoryId());
    }

    @Test
    @DisplayName("Should implement equals correctly")
    void productRecord_ShouldImplementEquals() {
        Product product1 = new Product("123", "Test", "Box", "Desc", new BigDecimal("100.00"), 12, "1", "2", null, true);
        Product product2 = new Product("123", "Test", "Box", "Desc", new BigDecimal("100.00"), 12, "1", "2", null, true);
        
        assertEquals(product1, product2);
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void productRecord_ShouldImplementHashCode() {
        Product product1 = new Product("123", "Test", "Box", "Desc", new BigDecimal("100.00"), 5, "1", "2", null, true);
        Product product2 = new Product("123", "Test", "Box", "Desc", new BigDecimal("100.00"), 5, "1", "2", null, true);
        
        assertEquals(product1.hashCode(), product2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString correctly")
    void productRecord_ShouldImplementToString() {
        Product product = new Product("123", "Test", "Box", "Desc", new BigDecimal("100.00"), 20, "1", "2", null, true);
        
        String toString = product.toString();
        assertTrue(toString.contains("123"));
        assertTrue(toString.contains("Test"));
        assertTrue(toString.contains("100.00"));
    }
}
