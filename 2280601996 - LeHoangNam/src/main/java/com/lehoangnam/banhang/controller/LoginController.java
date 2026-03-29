package com.lehoangnam.banhang.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lehoangnam.banhang.model.Account;
import com.lehoangnam.banhang.repository.AccountRepository;
import com.lehoangnam.banhang.service.EmailService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EmailService emailService;

    // ========================================
    // 1. ĐĂNG NHẬP (LOGIN)
    // ========================================
    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Account acc = accountRepository.findByUsername(username);

        if (acc != null && acc.getPassword().equals(password)) {
            String userEmail = acc.getEmail();

            if (userEmail == null || userEmail.isEmpty()) {
                model.addAttribute("error", "Tài khoản này chưa có Email để nhận OTP!");
                return "login";
            }

            // Tạo mã OTP và gửi qua Email
            String otp = emailService.generateOTP();
            session.setAttribute("otpCode", otp);
            session.setAttribute("pendingUser", username);
            session.setAttribute("authType", "LOGIN"); // Đánh dấu là đang đăng nhập

            emailService.sendOtpEmail(userEmail, otp);

            return "verify-otp";
        }

        model.addAttribute("error", "Sai tài khoản hoặc mật khẩu!");
        return "login";
    }

    // ========================================
    // 2. XÁC THỰC OTP (CHO CẢ LOGIN & QUÊN PASS)
    // ========================================
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String otp,
                             HttpSession session,
                             Model model) {

        String serverOtp = (String) session.getAttribute("otpCode");
        String authType = (String) session.getAttribute("authType");

        if (serverOtp != null && serverOtp.equals(otp)) {
            
            // Nếu là xác thực để Đăng nhập
            if ("LOGIN".equals(authType)) {
                String username = (String) session.getAttribute("pendingUser");
                Account acc = accountRepository.findByUsername(username);
                session.setAttribute("user", acc);
                
                // Dọn dẹp session
                session.removeAttribute("otpCode");
                session.removeAttribute("pendingUser");
                session.removeAttribute("authType");

                if ("ADMIN".equals(acc.getRole())) {
                    return "redirect:/admin/products";
                }
                return "redirect:/";
            } 
            
            // Nếu là xác thực để Quên mật khẩu -> Chuyển sang trang nhập Pass mới
            if ("FORGOT".equals(authType)) {
                return "reset-password"; 
            }
        }

        model.addAttribute("error", "Mã OTP không chính xác hoặc đã hết hạn!");
        return "verify-otp";
    }

    // ========================================
    // 3. QUÊN MẬT KHẨU (FORGOT PASSWORD)
    // ========================================
    @GetMapping("/forgot-password")
    public String showForgotPassword() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password/request")
    public String processForgotPassword(@RequestParam String email, HttpSession session, Model model) {
        
        Account acc = accountRepository.findByEmail(email);

        if (acc != null) {
            String otp = emailService.generateOTP();
            session.setAttribute("otpCode", otp);
            session.setAttribute("resetEmail", email);
            session.setAttribute("authType", "FORGOT"); // Đánh dấu là đang quên pass

            emailService.sendOtpEmail(email, otp);
            
            return "verify-otp"; 
        }

        model.addAttribute("error", "Email này không tồn tại trong hệ thống!");
        return "forgot-password";
    }

    // ========================================
    // 4. ĐẶT LẠI MẬT KHẨU MỚI (FIX LỖI 500)
    // ========================================
    @PostMapping("/reset-password")
    public String handleResetPassword(@RequestParam String newPassword, 
                                      @RequestParam String confirmPassword,
                                      HttpSession session, 
                                      Model model) {
        
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "reset-password";
        }

        String email = (String) session.getAttribute("resetEmail");
        Account acc = accountRepository.findByEmail(email);

        if (acc != null) {
            acc.setPassword(newPassword);
            accountRepository.save(acc);

            // Xóa hết session tạm
            session.removeAttribute("resetEmail");
            session.removeAttribute("authType");
            session.removeAttribute("otpCode");

            return "redirect:/login?message=reset_success";
        }

        return "redirect:/login";
    }

    // ========================================
    // 5. ĐĂNG KÝ (REGISTER)
    // ========================================
    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String email,
                           Model model) {

        if (accountRepository.findByUsername(username) != null) {
            model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
            return "register";
        }

        Account acc = new Account();
        acc.setUsername(username);
        acc.setPassword(password);
        acc.setEmail(email);
        acc.setRole("USER");

        accountRepository.save(acc);
        return "redirect:/login";
    }

    // ========================================
    // 6. ĐĂNG XUẤT (LOGOUT)
    // ========================================
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}