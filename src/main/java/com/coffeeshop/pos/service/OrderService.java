package com.coffeeshop.pos.service;

import com.coffeeshop.pos.entity.Order;
import com.coffeeshop.pos.entity.OrderDetail;
import com.coffeeshop.pos.entity.Product;
import com.coffeeshop.pos.repository.OrderRepository;
import com.coffeeshop.pos.repository.ProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order placeOrder(OrderRequest request, String cashierName) {
        Order order = new Order();
        order.setCashierName(cashierName);
        order.setPaymentMethod(request.getPaymentMethod());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            OrderDetail detail = new OrderDetail();
            detail.setProduct(product);
            detail.setProductName(product.getName());
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(product.getPrice());
            detail.setLineTotal(lineTotal);
            order.addDetail(detail);

            subtotal = subtotal.add(lineTotal);
            product.setStockQuantity(Math.max(0, product.getStockQuantity() - item.getQuantity()));
        }

        BigDecimal discount = request.getDiscount() == null ? BigDecimal.ZERO : request.getDiscount();
        BigDecimal tax = subtotal.subtract(discount).max(BigDecimal.ZERO).multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.subtract(discount).add(tax).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setDiscount(discount.setScale(2, RoundingMode.HALF_UP));
        order.setTax(tax);
        order.setTotal(total);
        return orderRepository.save(order);
    }

    public List<Order> allOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    public Order get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    public List<Order> ordersForDate(LocalDate date) {
        return orderRepository.findByOrderDateBetweenOrderByOrderDateDesc(startOf(date), endOf(date));
    }

    public long countForDate(LocalDate date) {
        return orderRepository.countByOrderDateBetween(startOf(date), endOf(date));
    }

    public BigDecimal revenueForDate(LocalDate date) {
        return zeroIfNull(orderRepository.sumRevenueBetween(startOf(date), endOf(date)));
    }

    public BigDecimal revenueBetween(LocalDate start, LocalDate end) {
        return zeroIfNull(orderRepository.sumRevenueBetween(startOf(start), endOf(end)));
    }

    public long countBetween(LocalDate start, LocalDate end) {
        return orderRepository.countByOrderDateBetween(startOf(start), endOf(end));
    }

    private LocalDateTime startOf(LocalDate date) {
        return date.atStartOfDay();
    }

    private LocalDateTime endOf(LocalDate date) {
        return date.atTime(LocalTime.MAX);
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
