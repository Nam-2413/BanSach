package com.lehoangnam.banhang.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    public String generateOTP() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    public void sendOtpEmail(String to, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Mã OTP xác thực - Bo 3am Store");
        message.setText("Mã xác thực của bạn là: " + otp);
        mailSender.send(message);
    }
}