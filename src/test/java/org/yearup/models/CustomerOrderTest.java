package org.yearup.models;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerOrderTest
{
    @Test
    void receiptKeepsTheUnitPriceAndAddressFromCheckout()
    {
        Profile profile = new Profile(15, "Alex", "Lee", "", "", "14 Park St", "Dallas", "TX", "75001");
        Product shirt = new Product(4, "T-shirt", new BigDecimal("19.99"), 2, "", "Blue", 5, false, "");
        CustomerOrder order = new CustomerOrder(profile);
        order.addItem(shirt, 3);

        shirt.setPrice(new BigDecimal("25.99"));
        profile.setAddress("99 New Address");

        assertEquals("14 Park St", order.getAddress());
        assertEquals(new BigDecimal("19.99"), order.getLineItems().get(0).getSalesPrice());
        assertEquals(new BigDecimal("59.97"), order.getTotal());
    }
}
