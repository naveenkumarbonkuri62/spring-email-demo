package com.nk.controller;

import com.nk.model.OtpDetails;
import com.nk.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Random;

@Controller
public class OtpController {

    @Autowired
    private EmailService emailService;

    @GetMapping("/")
    public String showEmailForm() {
        return "email-form";
    }

    @PostMapping("/send-otp")
    public String sendOtp(@RequestParam String email, HttpSession session, Model model) {
        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        long expiryTime = System.currentTimeMillis() + (5 * 60 * 1000); // 5 minutes

        OtpDetails otpDetails = new OtpDetails(otp, expiryTime);
        session.setAttribute("otpDetails", otpDetails);

        emailService.sendOtpEmail(email, otp);
        model.addAttribute("expiryTime", expiryTime);

        return "enter-otp";
    }

    @PostMapping("/validate-otp")
    public String validateOtp(@RequestParam String otp, HttpSession session, Model model) {
        OtpDetails otpDetails = (OtpDetails) session.getAttribute("otpDetails");

        if (otpDetails == null) {
            model.addAttribute("error", "Session expired. Please try again.");
            return "email-form";
        }

        long currentTime = System.currentTimeMillis();

        if (currentTime > otpDetails.getExpiryTime()) {
            model.addAttribute("error", "OTP expired. Please request a new one.");
            return "email-form";
        }

        if (!otp.equals(otpDetails.getOtp())) {
            model.addAttribute("error", "Invalid OTP. Please try again.");
            return "enter-otp";
        }

        return "home";
    }
}
