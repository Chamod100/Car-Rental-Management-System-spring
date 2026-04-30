package com.shounoop.carrentalspring.services.auth;

import com.shounoop.carrentalspring.dto.ResetPasswordRequestDto;
import com.shounoop.carrentalspring.dto.SignupRequest;
import com.shounoop.carrentalspring.dto.UserDto;
import com.shounoop.carrentalspring.entity.User;
import com.shounoop.carrentalspring.enums.UserRole;
import com.shounoop.carrentalspring.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final BCryptPasswordEncoder passwordEncoder;

    @PostConstruct
    public void createAdminAccount() {
        Optional<User> adminAccount = userRepository.findByUserRole(UserRole.ADMIN);

        if (adminAccount.isEmpty()) {
            User newAdminAccount = new User();
            newAdminAccount.setName("Admin");
            newAdminAccount.setEmail("admin@test.com");
            newAdminAccount.setPassword(new BCryptPasswordEncoder().encode("admin"));
            newAdminAccount.setUserRole(UserRole.ADMIN);
            userRepository.save(newAdminAccount);
            System.out.println("Admin account created successfully!");
        } else {
            System.out.println("Admin account already exists");
        }
    }

    @Override
    public UserDto createCustomer(SignupRequest signupRequest) {
        User user = new User();
        user.setName(signupRequest.getName());
        user.setEmail(signupRequest.getEmail());
        user.setPassword(new BCryptPasswordEncoder().encode(signupRequest.getPassword()));
        user.setUserRole(UserRole.CUSTOMER);

        User createdUser = userRepository.save(user);

        UserDto userDto = new UserDto();
        userDto.setId(createdUser.getId());
        userDto.setName(createdUser.getName());
        userDto.setEmail(createdUser.getEmail());
        userDto.setUserRole(createdUser.getUserRole());

        return userDto;
    }

    @Override
    public boolean hasCustomerWithEmail(String email) {
        return userRepository.findFirstByEmail(email).isPresent();
    }

    @Override
    public String sendOtpEmail(String email) {
        String otp = String.valueOf((int) ((Math.random() * 900000) + 100000));

        Optional<User> optionalUser = userRepository.findFirstByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            // user.setOtp(otp);
            // userRepository.save(user);
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("luxedrive.cars@gmail.com");
            message.setTo(email);
            message.setSubject("LUXEDRIVE - Email Verification Code");
            message.setText("Your OTP verification code for LUXEDRIVE is: " + otp);

            mailSender.send(message);
            System.out.println("Email Sent to: " + email);
            return otp;
        } catch (Exception e) {
            System.out.println("Error sending email: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean verifyOtp(String email, String userEnteredOtp) {
        return true;
    }

    @Override
    public boolean resetPassword(ResetPasswordRequestDto resetPasswordRequest) {
        Optional<User> optionalUser = userRepository.findFirstByEmail(resetPasswordRequest.getEmail());

        if (optionalUser.isPresent()) {
            boolean isValidOtp = verifyOtp(resetPasswordRequest.getEmail(), resetPasswordRequest.getOtp());

            if (isValidOtp) {
                User user = optionalUser.get();
                user.setPassword(new BCryptPasswordEncoder().encode(resetPasswordRequest.getNewPassword()));
                userRepository.save(user);
                return true;
            }
        }
        return false;
    }
}

//    @Override
//    public String sendOtp(String mobileNumber) {
//
//        String otp = String.valueOf((int)((Math.random() * 900000) + 100000));
//
//        System.out.println("-----------------------------------------");
//        System.out.println("LUXEDRIVE SMS SERVICE");
//        System.out.println("To: " + mobileNumber);
//        System.out.println("Message: Your OTP for LUXEDRIVE is " + otp);
//        System.out.println("-----------------------------------------");
//
//        return otp;
//    }