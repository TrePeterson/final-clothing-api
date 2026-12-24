package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.CategoryRepository;
import org.yearup.repository.ProductRepository;
import org.yearup.repository.UserRepository;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({ShoppingCartService.class, ProfileService.class, OrderService.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class CartCheckoutTest
{
    @Autowired private ShoppingCartService carts;
    @Autowired private OrderService orders;
    @Autowired private ProfileService profiles;
    @Autowired private UserRepository users;
    @Autowired private CategoryRepository categories;
    @Autowired private ProductRepository products;
    @Autowired private JdbcTemplate sql;

    private int userId;
    private int categoryId;
    private int shirt;

    @BeforeEach
    void createShopperAndProduct()
    {
        userId = newShopper();
        categoryId = categories.save(new Category(0, "Apparel", "Clothing")).getCategoryId();
        shirt = newProduct("T-shirt", 8);
    }

    private int newShopper()
    {
        User user = users.save(new User(0, UUID.randomUUID().toString(), "unused", "ROLE_USER"));
        profiles.create(new Profile(user.getId(), "Alex", "Lee", "", "", "20 Park St", "Dallas", "TX", "75001"));
        return user.getId();
    }

    private int newProduct(String name, int stock)
    {
        Product product = new Product(0, name, new BigDecimal("12.50"), categoryId,
                "Cotton", "Black", stock, false, "shirt.jpg");
        return products.save(product).getProductId();
    }

    private void assertStock(int productId, int expected)
    {
        assertEquals(expected, products.findById(productId).orElseThrow().getStock());
    }

    @Test
    void quantitiesAndClearOnlyAffectTheCurrentShopper()
    {
        int otherUser = newShopper();
        carts.add(otherUser, shirt);
        carts.add(userId, shirt);
        assertEquals(2, carts.add(userId, shirt).get(shirt).getQuantity());

        ShoppingCart updated = carts.updateQuantity(userId, shirt, 3);
        assertEquals(new BigDecimal("37.50"), updated.getTotal());
        assertTrue(carts.clear(userId).getItems().isEmpty());
        assertTrue(carts.getByUserId(userId).getItems().isEmpty());
        assertEquals(1, carts.getByUserId(otherUser).get(shirt).getQuantity());
    }

    @Test
    void invalidUpdatesKeepTheSavedQuantity()
    {
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> carts.updateQuantity(userId, shirt, 1)).getStatusCode());
        carts.add(userId, shirt);
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> carts.updateQuantity(userId, shirt, 0)).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> carts.updateQuantity(userId, shirt, 9)).getStatusCode());
        assertEquals(1, carts.getByUserId(userId).get(shirt).getQuantity());
    }

    @Test
    void checkoutSnapshotsTheShippingAddressAndUnitPriceAndPersistsEachLine()
    {
        int hat = newProduct("Hat", 3);
        carts.add(userId, shirt);
        carts.updateQuantity(userId, shirt, 2);
        carts.add(userId, hat);

        CustomerOrder receipt = orders.checkout(userId);
        assertTrue(receipt.getOrderId() > 0);
        assertEquals(new BigDecimal("37.50"), receipt.getTotal());
        assertEquals("20 Park St", sql.queryForObject(
                "SELECT address FROM orders WHERE order_id = ?", String.class, receipt.getOrderId()));
        assertEquals(2, sql.queryForObject(
                "SELECT COUNT(*) FROM order_line_items WHERE order_id = ?", Integer.class, receipt.getOrderId()));
        assertEquals(new BigDecimal("12.50"), sql.queryForObject(
                "SELECT sales_price FROM order_line_items WHERE order_id = ? AND product_id = ?",
                BigDecimal.class, receipt.getOrderId(), shirt));
        assertStock(shirt, 6);
        assertStock(hat, 2);
        assertTrue(carts.getByUserId(userId).getItems().isEmpty());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> orders.checkout(userId)).getStatusCode());
    }

    @Test
    void shortageOnALaterItemRollsBackTheWholeOrder()
    {
        int hat = newProduct("Hat", 1);
        carts.add(userId, shirt);
        carts.add(userId, hat);
        sql.update("UPDATE products SET stock = 0 WHERE product_id = ?", hat);

        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> orders.checkout(userId)).getStatusCode());

        assertStock(shirt, 8);
        assertEquals(2, carts.getByUserId(userId).getItems().size());
        assertEquals(0, sql.queryForObject("SELECT COUNT(*) FROM orders WHERE user_id = ?", Integer.class, userId));
    }

    @Test
    void profileUpdatesUseTheAuthenticatedUserAndCheckoutRequiresTheirAddress()
    {
        int otherUser = newShopper();
        Profile input = new Profile(otherUser, "Sam", "Lee", "", "", "", "", "", "");
        profiles.update(userId, input);
        assertEquals("Sam", profiles.getByUserId(userId).getFirstName());
        assertEquals("Alex", profiles.getByUserId(otherUser).getFirstName());

        carts.add(userId, shirt);
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> orders.checkout(userId)).getStatusCode());
        assertEquals(1, carts.getByUserId(userId).get(shirt).getQuantity());
    }

    @Test
    void simultaneousAddsToAnEmptyCartKeepBothUnits() throws Exception
    {
        CyclicBarrier start = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try
        {
            java.util.concurrent.Callable<ShoppingCart> add = () -> {
                start.await(10, TimeUnit.SECONDS);
                return carts.add(userId, shirt);
            };
            Future<ShoppingCart> first = pool.submit(add);
            Future<ShoppingCart> second = pool.submit(add);
            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);
            assertEquals(2, carts.getByUserId(userId).get(shirt).getQuantity());
        }
        finally
        {
            pool.shutdownNow();
        }
    }
}
