package com.coffeeshop.pos.service;

import com.coffeeshop.pos.entity.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderRequest {

    @NotEmpty
    private List<OrderItemRequest> items = new ArrayList<>();

    @DecimalMin("0.00")
    private BigDecimal discount = BigDecimal.ZERO;

    @NotNull
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
