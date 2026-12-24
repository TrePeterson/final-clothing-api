package org.yearup.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;

import java.util.List;
import java.util.Optional;

public interface ShoppingCartRepository extends JpaRepository<CartItem, Integer>
{
    List<CartItem> findByUserIdOrderByProductId(int userId);
    CartItem findByUserIdAndProductId(int userId, int productId);
    void deleteByUserId(int userId);

    @Query("""
            select new org.yearup.models.ShoppingCartItem(p, c.quantity)
            from CartItem c join Product p on p.productId = c.productId
            where c.userId = :userId order by p.productId
            """)
    List<ShoppingCartItem> loadItems(int userId);

    // A user row exists even when their cart is empty. All writes to that cart share this lock.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :userId")
    Optional<User> lockCartOwner(int userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.productId = :productId")
    Optional<Product> lockProduct(int productId);
}
