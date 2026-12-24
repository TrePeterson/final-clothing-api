package org.yearup.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({CategoryService.class, ProductService.class})
class CatalogServiceTest
{
    @Autowired private CategoryService categories;
    @Autowired private ProductService products;
    @Autowired private ProductRepository productRepository;
    @Autowired private EntityManager entityManager;

    @Test
    void searchReturnsFeaturedAndOrdinaryProductsAndCombinesAllFourFilters()
    {
        int tops = categories.create(new Category(0, "Tops", "")).getCategoryId();
        int shoes = categories.create(new Category(0, "Shoes", "")).getCategoryId();
        Product tee = products.create(item("Tee", "20.00", tops, "Blue", false));
        Product hoodie = products.create(item("Hoodie", "50.00", tops, "Blue", true));
        products.create(item("Tank", "15.00", tops, "Blue", false));
        products.create(item("Jacket", "75.00", tops, "Blue", false));
        products.create(item("Polo", "35.00", tops, "Red", true));
        products.create(item("Sneakers", "45.00", shoes, "Blue", true));

        assertEquals(productRepository.count(), products.search(null, null, null, null).size());
        List<Product> matches = products.search(tops, new BigDecimal("20.00"), new BigDecimal("50.00"), "blue");
        assertEquals(List.of(tee.getProductId(), hoodie.getProductId()),
                matches.stream().map(Product::getProductId).sorted().toList());
    }

    @Test
    void updatingProductPersistsStockOnTheOriginalRow()
    {
        int tops = categories.create(new Category(0, "Tops", "")).getCategoryId();
        Product saved = products.create(item("Tee", "20.00", tops, "Blue", false));
        long countBefore = productRepository.count();

        Product change = item("Updated Tee", "24.00", tops, "Green", true);
        change.setStock(27);
        products.update(saved.getProductId(), change);
        entityManager.flush();
        entityManager.clear();

        Product stored = products.getById(saved.getProductId());
        assertEquals("Updated Tee", stored.getName());
        assertEquals(27, stored.getStock());
        assertEquals(countBefore, productRepository.count());
    }

    @Test
    void categoryIdInUrlDeterminesWhichRowIsUpdatedAndDeleted()
    {
        Category tops = categories.create(new Category(0, "Tops", "Upper body"));
        Category shoes = categories.create(new Category(0, "Shoes", "Footwear"));
        categories.update(tops.getCategoryId(), new Category(shoes.getCategoryId(), "Shirts", "New description"));
        entityManager.flush();
        entityManager.clear();

        assertEquals("Shirts", categories.getById(tops.getCategoryId()).getName());
        assertEquals("Shoes", categories.getById(shoes.getCategoryId()).getName());
        categories.delete(tops.getCategoryId());
        ResponseStatusException missing = assertThrows(ResponseStatusException.class,
                () -> categories.getById(tops.getCategoryId()));
        assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());
    }

    private static Product item(String name, String price, int categoryId, String color, boolean featured)
    {
        return new Product(0, name, new BigDecimal(price), categoryId, "", color, 5, featured, "");
    }
}
