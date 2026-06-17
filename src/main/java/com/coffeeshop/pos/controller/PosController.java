package com.coffeeshop.pos.controller;

import com.coffeeshop.pos.entity.PaymentMethod;
import com.coffeeshop.pos.repository.CategoryRepository;
import com.coffeeshop.pos.service.OrderRequest;
import com.coffeeshop.pos.service.OrderService;
import com.coffeeshop.pos.service.ProductService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PosController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;
    private final OrderService orderService;

    public PosController(ProductService productService,
                         CategoryRepository categoryRepository,
                         OrderService orderService) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
        this.orderService = orderService;
    }

    @GetMapping("/pos")
    public String pos(@RequestParam(required = false) String keyword,
                      @RequestParam(required = false) Long categoryId,
                      Model model) {
        model.addAttribute("products", productService.search(keyword, categoryId));
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("orderRequest", new OrderRequest());
        return "pos/index";
    }

    @PostMapping("/pos/order")
    public String placeOrder(@Valid @ModelAttribute OrderRequest orderRequest,
                             BindingResult result,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please add at least one valid cart item.");
            return "redirect:/pos";
        }
        var order = orderService.placeOrder(orderRequest, principal.getName());
        redirectAttributes.addFlashAttribute("success", "Order placed successfully.");
        return "redirect:/orders/" + order.getId();
    }
}
