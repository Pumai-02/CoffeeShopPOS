package com.coffeeshop.pos.controller;

import com.coffeeshop.pos.service.OrderService;
import com.coffeeshop.pos.service.ReportService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReportController {

    private final OrderService orderService;
    private final ReportService reportService;

    public ReportController(OrderService orderService, ReportService reportService) {
        this.orderService = orderService;
        this.reportService = reportService;
    }

    @GetMapping("/reports/daily")
    public String daily(@RequestParam(required = false) String date, Model model) {
        LocalDate reportDate;
        try {
            reportDate = date == null || date.isBlank() ? LocalDate.now() : LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            reportDate = LocalDate.now();
        }
        model.addAttribute("date", reportDate);
        model.addAttribute("orders", orderService.ordersForDate(reportDate));
        model.addAttribute("orderCount", orderService.countForDate(reportDate));
        model.addAttribute("revenue", orderService.revenueForDate(reportDate));
        model.addAttribute("bestSellers", reportService.bestSellingProducts(reportDate, reportDate));
        return "reports/daily";
    }

    @GetMapping("/reports/monthly")
    public String monthly(@RequestParam(required = false) String month, Model model) {
        YearMonth reportMonth;
        try {
            reportMonth = month == null || month.isBlank() ? YearMonth.now() : YearMonth.parse(month);
        } catch (DateTimeParseException ex) {
            reportMonth = YearMonth.now();
        }
        LocalDate start = reportMonth.atDay(1);
        LocalDate end = reportMonth.atEndOfMonth();
        model.addAttribute("month", reportMonth);
        model.addAttribute("orderCount", orderService.countBetween(start, end));
        model.addAttribute("revenue", orderService.revenueBetween(start, end));
        model.addAttribute("bestSellers", reportService.bestSellingProducts(start, end));
        return "reports/monthly";
    }
}
