package com.coffeeshop.pos.service;

import com.coffeeshop.pos.repository.OrderDetailRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final OrderDetailRepository orderDetailRepository;

    public ReportService(OrderDetailRepository orderDetailRepository) {
        this.orderDetailRepository = orderDetailRepository;
    }

    public List<Object[]> bestSellingProducts(LocalDate start, LocalDate end) {
        return orderDetailRepository.bestSellingProducts(start.atStartOfDay(), end.atTime(LocalTime.MAX));
    }
}
