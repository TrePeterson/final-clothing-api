package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;

@Service
@Transactional
public class ShoppingCartService
{
    private final ShoppingCartRepository carts;

    public ShoppingCartService(ShoppingCartRepository carts)
    {
        this.carts = carts;
    }

    @Transactional(readOnly = true)
    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();
        carts.loadItems(userId).forEach(cart::add);
        return cart;
    }

    public ShoppingCart add(int userId, int productId)
    {
        lockCart(userId);
        Product product = lockProduct(productId);
        CartItem item = carts.findByUserIdAndProductId(userId, productId);
        if (item == null)
        {
            item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(0);
        }
        if (item.getQuantity() >= product.getStock())
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No more units of this item are available.");
        }
        item.setQuantity(item.getQuantity() + 1);
        carts.save(item);
        return getByUserId(userId);
    }

    public ShoppingCart updateQuantity(int userId, int productId, int quantity)
    {
        if (quantity < 1)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be at least one.");
        }
        lockCart(userId);
        Product product = lockProduct(productId);
        CartItem item = carts.findByUserIdAndProductId(userId, productId);
        if (item == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This product is not in your cart.");
        }
        if (quantity > product.getStock())
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Requested quantity exceeds available stock.");
        }
        item.setQuantity(quantity);
        return getByUserId(userId);
    }

    public ShoppingCart clear(int userId)
    {
        lockCart(userId);
        carts.deleteByUserId(userId);
        return new ShoppingCart();
    }

    void lockCart(int userId)
    {
        carts.lockCartOwner(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
    }

    Product lockProduct(int productId)
    {
        return carts.lockProduct(productId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
    }
}
