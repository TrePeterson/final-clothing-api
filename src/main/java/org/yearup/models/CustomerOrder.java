package org.yearup.models;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class CustomerOrder
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private int orderId;

    @Column(name = "user_id")
    private int userId;
    private LocalDateTime date;
    private String address;
    private String city;
    private String state;
    private String zip;
    @Column(name = "shipping_amount")
    private BigDecimal shippingAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    private List<OrderLineItem> lineItems = new ArrayList<>();

    protected CustomerOrder() {}

    public CustomerOrder(Profile profile)
    {
        userId = profile.getUserId();
        date = LocalDateTime.now();
        address = profile.getAddress();
        city = profile.getCity();
        state = profile.getState();
        zip = profile.getZip();
    }

    public void addItem(Product product, int quantity)
    {
        lineItems.add(new OrderLineItem(this, product, quantity));
    }

    public int getOrderId() { return orderId; }
    public int getUserId() { return userId; }
    public LocalDateTime getDate() { return date; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZip() { return zip; }
    public BigDecimal getShippingAmount() { return shippingAmount; }
    public List<OrderLineItem> getLineItems() { return lineItems; }

    public BigDecimal getTotal()
    {
        return lineItems.stream().map(OrderLineItem::getLineTotal).reduce(shippingAmount, BigDecimal::add);
    }
}
