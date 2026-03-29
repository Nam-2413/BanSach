package com.lehoangnam.banhang.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.lehoangnam.banhang.model.Order;
import com.lehoangnam.banhang.model.Product;
import com.lehoangnam.banhang.repository.OrderRepository;
import com.lehoangnam.banhang.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/")
    public String index(Model model,
                        @RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "category", required = false) String category) {

        List<Product> list;

        if (category != null && !category.isEmpty()) {
            list = productRepository.findByCategory(category);
        } else if (keyword != null && !keyword.isEmpty()) {
            list = productRepository.findByNameContainingIgnoreCase(keyword);
        } else {
            list = productRepository.findAll();
        }

        model.addAttribute("listProducts", list);
        model.addAttribute("categories", productRepository.findAllCategories());

        return "index";
    }

    @GetMapping("/product/{id}")
    public String viewDetail(@PathVariable @NonNull Long id, Model model) {

        Product product = productRepository.findById(id).orElse(null);
        if (product == null) return "redirect:/";

        model.addAttribute("product", product);
        return "detail";
    }

    @GetMapping("/my-orders")
    public String viewMyOrders(HttpSession session,
                              @RequestParam(value = "phone", required = false) String phone,
                              Model model) {

        String searchPhone = (phone != null && !phone.isEmpty())
                ? phone
                : (String) session.getAttribute("customerPhone");

        if (searchPhone == null || searchPhone.trim().isEmpty()) {
            model.addAttribute("myOrders", List.of());
            return "my-orders";
        }

        String finalPhone = searchPhone.trim();

        List<Order> myOrders = orderRepository.findAll().stream()
                .filter(o -> o.getPhoneNumber() != null && o.getPhoneNumber().equals(finalPhone))
                .filter(o -> o.getDeleted() == null || o.getDeleted() == 0)
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .collect(Collectors.toList());

        model.addAttribute("myOrders", myOrders);
        model.addAttribute("currentPhone", finalPhone);

        session.setAttribute("customerPhone", finalPhone);

        return "my-orders";
    }
}