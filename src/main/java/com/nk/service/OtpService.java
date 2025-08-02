package com.nk.service;

import com.nk.model.OtpDetails;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private ConcurrentHashMap<String, OtpDetails> otpMap = new ConcurrentHashMap<>();
    private static final long OTP_VALID_DURATION = 5 * 60 * 1000; // 5 minutes

    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    public void saveOtp(String email, String otp) {
        long expiryTime = System.currentTimeMillis() + OTP_VALID_DURATION;
        otpMap.put(email, new OtpDetails(otp, expiryTime));
    }

    public boolean validateOtp(String email, String inputOtp) {
        OtpDetails otpDetails = otpMap.get(email);
        if (otpDetails == null || System.currentTimeMillis() > otpDetails.getExpiryTime()) {
            otpMap.remove(email);
            return false;
        }
        return otpDetails.getOtp().equals(inputOtp);
    }

    public void clearOtp(String email) {
        otpMap.remove(email);
    }
}
