package com.lehoangnam.banhang.controller;

import java.util.Date; // Dùng Date để khớp với Model Order
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.lehoangnam.banhang.model.Order;
import com.lehoangnam.banhang.model.Product;
import com.lehoangnam.banhang.repository.OrderRepository;
import com.lehoangnam.banhang.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @SuppressWarnings("unchecked")
    @PostMapping("/add")
    public String addToCart(@RequestParam Long id, 
                            @RequestParam(defaultValue = "1") int quantity, 
                            HttpSession session) {
        if (id == null) return "redirect:/";
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();
        
        cart.put(id, cart.getOrDefault(id, 0) + quantity);
        session.setAttribute("cart", cart);
        return "redirect:/product/" + id;
    }

    @SuppressWarnings("unchecked")
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id, HttpSession session) {
        if (id == null) return "redirect:/cart";
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart != null) {
            cart.remove(id);
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }

    @SuppressWarnings("unchecked")
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        Map<Product, Integer> cartDetails = new HashMap<>();
        if (cart != null) {
            for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
                Long productId = entry.getKey();
                if (productId != null) {
                    productRepository.findById(productId).ifPresent(p -> 
                        cartDetails.put(p, entry.getValue()));
                }
            }
        }
        model.addAttribute("cartDetails", cartDetails);
        model.addAttribute("total", calculateTotal(cartDetails));
        return "cart"; 
    }

    @SuppressWarnings("unchecked")
    @GetMapping("/checkout")
    public String showCheckout(HttpSession session, Model model) {
        if (session.getAttribute("user") == null) return "redirect:/login";
        
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        Map<Product, Integer> cartDetails = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Long productId = entry.getKey();
            if (productId != null) {
                productRepository.findById(productId).ifPresent(p -> 
                    cartDetails.put(p, entry.getValue()));
            }
        }
        model.addAttribute("total", calculateTotal(cartDetails));
        return "checkout"; 
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/checkout")
    public String processCheckout(@RequestParam String fullName,
                                  @RequestParam String phone,
                                  @RequestParam String note,
                                  HttpSession session) {
        if (session.getAttribute("user") == null) return "redirect:/login";

        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        // Tạo đơn hàng mới
        Order order = new Order();
        order.setCustomerName(fullName);
        order.setPhoneNumber(phone);
        order.setNote(note);
        
        // FIX: Chuyển sang dùng java.util.Date() để hết lỗi đỏ
        order.setOrderDate(new Date()); 
        
        order.setStatus("PENDING");
        order.setDeleted(0);

        double total = 0;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Long productId = entry.getKey();
            if (productId != null) {
                Product p = productRepository.findById(productId).orElse(null);
                if (p != null) total += p.getSalePrice() * entry.getValue();
            }
        }
        order.setTotalAmount(total);

        // Lưu vào MySQL
        orderRepository.save(order);

        session.removeAttribute("cart");
        return "redirect:/"; 
    }
    @PostMapping("/order/cancel")
public String cancelOrder(@RequestParam Long orderId, 
                          @RequestParam String reason, 
                          RedirectAttributes ra) {
    orderRepository.findById(orderId).ifPresent(o -> {
        o.setStatus("CANCELLED");
        o.setCancelReason(reason); // Lưu lý do khách nhập
        orderRepository.save(o);
        ra.addFlashAttribute("message", "Đã gửi yêu cầu hủy đơn hàng.");
    });
    return "redirect:/my-orders?phone=" + orderRepository.findById(orderId).get().getPhoneNumber();
}
    private double calculateTotal(Map<Product, Integer> details) {
        return details.entrySet().stream()
                .filter(e -> e.getKey() != null)
                .mapToDouble(e -> e.getKey().getSalePrice() * e.getValue())
                .sum();
    }
}