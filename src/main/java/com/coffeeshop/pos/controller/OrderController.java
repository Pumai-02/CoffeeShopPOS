package com.coffeeshop.pos.controller;

import com.coffeeshop.pos.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public String history(Model model) {
        model.addAttribute("orders", orderService.allOrders());
        return "orders/history";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.get(id));
        return "orders/detail";
    }

    @GetMapping("/orders/{id}/receipt")
    public String receipt(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.get(id));
        return "orders/receipt";
    }
}
