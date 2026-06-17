package com.coffeeshop.pos.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.coffeeshop.pos.repository.ProductRepository;
import com.coffeeshop.pos.service.OrderService;

@Controller
public class DashboardController {

    private final OrderService orderService;
    private final ProductRepository productRepository;

    public DashboardController(OrderService orderService, ProductRepository productRepository) {
        this.orderService = orderService;
        this.productRepository = productRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDate today = LocalDate.now();

        model.addAttribute("todayOrders", orderService.ordersForDate(today));
        model.addAttribute("todaySales", orderService.countForDate(today));
        model.addAttribute("totalOrders", orderService.allOrders().size());
        model.addAttribute("todayRevenue", orderService.revenueForDate(today));
        model.addAttribute("totalRevenue", orderService.revenueBetween(LocalDate.of(2000, 1, 1), today));
        model.addAttribute("productsCount", productRepository.findByActiveTrueOrderByNameAsc().size());
        return "dashboard/index";
    }
}
