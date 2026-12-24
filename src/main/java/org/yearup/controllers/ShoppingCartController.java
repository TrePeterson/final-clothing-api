package org.yearup.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.ShoppingCart;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    private final ShoppingCartService carts;
    private final UserService users;

    public ShoppingCartController(ShoppingCartService carts, UserService users)
    {
        this.carts = carts;
        this.users = users;
    }

    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        return carts.getByUserId(users.getIdByUsername(principal.getName()));
    }

    @PostMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingCart add(Principal principal, @PathVariable int productId)
    {
        return carts.add(users.getIdByUsername(principal.getName()), productId);
    }

    public record QuantityUpdate(@NotNull @Positive Integer quantity) {}

    @PutMapping("/products/{productId}")
    public ShoppingCart update(Principal principal, @PathVariable int productId,
                               @Valid @RequestBody QuantityUpdate update)
    {
        return carts.updateQuantity(users.getIdByUsername(principal.getName()), productId, update.quantity());
    }

    @DeleteMapping
    public ShoppingCart clear(Principal principal)
    {
        return carts.clear(users.getIdByUsername(principal.getName()));
    }
}
