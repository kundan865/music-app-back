package com.kundan.music_app.controller;

import com.kundan.music_app.dtos.UserDto;
import com.kundan.music_app.request.ForgetPasswordRequest;
import com.kundan.music_app.request.LoginRequest;
import com.kundan.music_app.request.SignupRequest;
import com.kundan.music_app.request.VerifyEmailRequest;
import com.kundan.music_app.response.TokenResponse;
import com.kundan.music_app.services.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @PostMapping("/signup")
    public ResponseEntity<String> signupHandler(@RequestBody SignupRequest request) {
        return ResponseEntity.ok(userService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> loginHandler(@RequestBody LoginRequest request,
                                                      HttpServletResponse response) {

        return ResponseEntity.ok(userService.login(request, response));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logoutUserHandler(HttpServletRequest request, HttpServletResponse response) {
        return ResponseEntity.ok(userService.logout(request, response));
    }


    @PutMapping(value = "/update/profile/{userId}", consumes = "multipart/form-data")
    public ResponseEntity<UserDto> updateUserHandler(
            @PathVariable String userId,
            @RequestPart(value = "firstName", required = false) String firstName,
            @RequestPart(value = "lastName", required = false) String lastName,
            @RequestPart(value = "phoneNumber", required = false) String phoneNumber,
            @RequestPart(value = "address", required = false) String address,
            @RequestPart(value = "city", required = false) String city,
            @RequestPart(value = "zipcode", required = false) String zipcode,
            @RequestPart(value = "profilePic", required = false) MultipartFile file
    ) throws IOException {

        UserDto user = userService.updateUser(userId, firstName, lastName,
                phoneNumber, address, city, zipcode, file);

        return ResponseEntity.ok(user);
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyEmailHandler(@RequestBody VerifyEmailRequest request) {
        return ResponseEntity.ok(userService.verifyEmail(request));
    }

    @PostMapping("/send-otp/{email}")
    public ResponseEntity<String> sendOtp(@PathVariable String email) {
        return ResponseEntity.ok(userService.sendOtp(email));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPasswordHandler(@RequestBody ForgetPasswordRequest request) {
        return ResponseEntity.ok(userService.forgetPassword(request.getEmail(), request.getPassword()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshTokenHandler(
            HttpServletRequest request,
            HttpServletResponse response) {
        return ResponseEntity.ok(userService.refreshToken(request, response));
    }
}
