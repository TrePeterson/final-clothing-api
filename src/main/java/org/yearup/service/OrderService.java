package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.CustomerOrder;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class OrderService
{
    private final ShoppingCartService carts;
    private final ShoppingCartRepository cartRows;
    private final ProfileService profiles;
    private final OrderRepository orders;

    public OrderService(ShoppingCartService carts, ShoppingCartRepository cartRows,
                        ProfileService profiles, OrderRepository orders)
    {
        this.carts = carts;
        this.cartRows = cartRows;
        this.profiles = profiles;
        this.orders = orders;
    }

    @Transactional
    public CustomerOrder checkout(int userId)
    {
        carts.lockCart(userId);
        // Every checkout takes inventory locks in product ID order.
        List<CartItem> rows = cartRows.findByUserIdOrderByProductId(userId);
        if (rows.isEmpty())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your cart is empty.");
        }
        Profile profile = profiles.getByUserId(userId);
        if (profile.getAddress().isBlank() || profile.getAddress().length() > 100
                || profile.getCity().isBlank() || profile.getState().isBlank() || profile.getZip().isBlank())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Add a shipping address (up to 100 characters), city, state and ZIP to your profile.");
        }

        CustomerOrder order = new CustomerOrder(profile);
        for (CartItem row : rows)
        {
            Product product = carts.lockProduct(row.getProductId());
            if (row.getQuantity() < 1 || row.getQuantity() > product.getStock())
            {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Check the quantity for " + product.getName() + ".");
            }
            order.addItem(product, row.getQuantity());
            product.setStock(product.getStock() - row.getQuantity());
        }
        orders.save(order);
        cartRows.deleteAll(rows);
        return order;
    }
}
