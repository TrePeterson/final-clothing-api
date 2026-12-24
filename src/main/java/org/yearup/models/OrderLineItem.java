package org.yearup.models;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "order_line_items")
public class OrderLineItem
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_item_id")
    private int orderLineItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(name = "sales_price")
    private BigDecimal salesPrice;
    private int quantity;
    private BigDecimal discount = BigDecimal.ZERO;

    protected OrderLineItem() {}

    OrderLineItem(CustomerOrder order, Product product, int quantity)
    {
        this.order = order;
        this.product = product;
        salesPrice = product.getPrice();
        this.quantity = quantity;
    }

    public int getOrderLineItemId() { return orderLineItemId; }
    public int getOrderId() { return order.getOrderId(); }
    public Product getProduct() { return product; }
    public BigDecimal getSalesPrice() { return salesPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getDiscount() { return discount; }

    public BigDecimal getLineTotal()
    {
        return salesPrice.multiply(BigDecimal.valueOf(quantity))
                .multiply(BigDecimal.ONE.subtract(discount)).setScale(2, RoundingMode.HALF_UP);
    }
}
