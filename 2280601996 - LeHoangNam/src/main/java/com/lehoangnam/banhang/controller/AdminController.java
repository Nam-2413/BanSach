package com.lehoangnam.banhang.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.lehoangnam.banhang.model.Account;
import com.lehoangnam.banhang.model.Order;
import com.lehoangnam.banhang.model.Product;
import com.lehoangnam.banhang.repository.OrderRepository;
import com.lehoangnam.banhang.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private final String UPLOAD_DIR = "src/main/resources/static/images/";

    private boolean checkAdmin(HttpSession session) {
        Account user = (Account) session.getAttribute("user");
        return user != null && "ADMIN".equals(user.getRole());
    }

    @GetMapping("/products")
    public String listProducts(HttpSession session, Model model) {
        if (!checkAdmin(session)) return "redirect:/login";

        List<Product> products = productRepository.findAll();
        List<Order> allOrders = orderRepository.findAll();

        double totalRevenue = allOrders.stream()
                .filter(o -> (o.getDeleted() == null || o.getDeleted() == 0)
                        && "CONFIRMED".equals(o.getStatus()))
                .mapToDouble(Order::getTotalAmount)
                .sum();

        long activeOrderCount = allOrders.stream()
                .filter(o -> o.getDeleted() == null || o.getDeleted() == 0)
                .count();

        model.addAttribute("listProducts", products);
        model.addAttribute("totalProducts", products.size());
        model.addAttribute("totalOrders", activeOrderCount);
        model.addAttribute("totalRevenue", totalRevenue);

        return "admin/products";
    }

    @GetMapping("/product/add")
    public String showAddForm(HttpSession session, Model model) {
        if (!checkAdmin(session)) return "redirect:/login";
        model.addAttribute("product", new Product());
        return "admin/product-form";
    }

    @GetMapping("/product/edit/{id}")
    public String showEditForm(@PathVariable @NonNull Long id,
                               HttpSession session,
                               Model model) {

        if (!checkAdmin(session)) return "redirect:/login";

        productRepository.findById(id)
                .ifPresent(p -> model.addAttribute("product", p));

        return "admin/product-form";
    }

    @PostMapping("/product/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("imageFile") MultipartFile imageFile,
                              HttpSession session,
                              RedirectAttributes ra) {

        if (!checkAdmin(session)) return "redirect:/login";

        try {
            if (!imageFile.isEmpty()) {
                String fileName = imageFile.getOriginalFilename();
                Path path = Paths.get(UPLOAD_DIR + fileName);

                Files.createDirectories(path.getParent());
                Files.write(path, imageFile.getBytes());

                product.setImage(fileName);

            } else {
                Long id = product.getId();
                if (id != null) {
                    productRepository.findById(id)
                            .ifPresent(old -> product.setImage(old.getImage()));
                }
            }

        } catch (IOException e) {
            ra.addFlashAttribute("error", "Lỗi upload ảnh!");
        }

        if (product.getDiscount() == null || product.getDiscount() < 0) {
            product.setDiscount(0);
        }

        productRepository.save(product);
        ra.addFlashAttribute("message", "Đã lưu sản phẩm!");

        return "redirect:/admin/products";
    }

    @GetMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable @NonNull Long id,
                                HttpSession session,
                                RedirectAttributes ra) {

        if (!checkAdmin(session)) return "redirect:/login";

        productRepository.deleteById(id);
        ra.addFlashAttribute("message", "Đã xóa!");

        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String listOrders(HttpSession session, Model model) {
        if (!checkAdmin(session)) return "redirect:/login";

        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> o.getDeleted() == null || o.getDeleted() == 0)
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .collect(Collectors.toList());

        model.addAttribute("listOrders", orders);
        return "admin/orders";
    }

    @GetMapping("/order/detail/{id}")
    public String viewOrderDetail(@PathVariable @NonNull Long id,
                                  HttpSession session,
                                  Model model) {

        if (!checkAdmin(session)) return "redirect:/login";

        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) return "redirect:/admin/orders";

        model.addAttribute("order", order);
        return "admin/order-detail";
    }

    @PostMapping("/order/update-status")
    public String updateOrderStatus(@RequestParam @NonNull Long orderId,
                                    @RequestParam String status,
                                    HttpSession session,
                                    RedirectAttributes ra) {

        if (!checkAdmin(session)) return "redirect:/login";

        orderRepository.findById(orderId).ifPresent(o -> {
            o.setStatus(status);
            orderRepository.save(o);
            ra.addFlashAttribute("message", "Đã cập nhật!");
        });

        return "redirect:/admin/order/detail/" + orderId;
    }

    @GetMapping("/order/delete/{id}")
    public String deleteOrder(@PathVariable @NonNull Long id,
                              HttpSession session) {

        if (!checkAdmin(session)) return "redirect:/login";

        orderRepository.findById(id).ifPresent(o -> {
            o.setDeleted(1);
            orderRepository.save(o);
        });

        return "redirect:/admin/orders";
    }

    @GetMapping("/orders/history")
    public String viewHistory(HttpSession session, Model model) {
        if (!checkAdmin(session)) return "redirect:/login";

        List<Order> list = orderRepository.findAll().stream()
                .filter(o -> o.getDeleted() != null && o.getDeleted() == 1)
                .collect(Collectors.toList());

        model.addAttribute("listOrders", list);
        return "admin/history";
    }

    @GetMapping("/order/restore/{id}")
    public String restoreOrder(@PathVariable @NonNull Long id,
                               HttpSession session,
                               RedirectAttributes ra) {

        if (!checkAdmin(session)) return "redirect:/login";

        orderRepository.findById(id).ifPresent(o -> {
            o.setDeleted(0);
            orderRepository.save(o);
            ra.addFlashAttribute("message", "Đã khôi phục!");
        });

        return "redirect:/admin/orders/history";
    }
}