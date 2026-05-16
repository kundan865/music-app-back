package com.kundan.music_app.services.service;

import com.kundan.music_app.dtos.UserDto;
import com.kundan.music_app.request.LoginRequest;
import com.kundan.music_app.request.SignupRequest;
import com.kundan.music_app.request.VerifyEmailRequest;
import com.kundan.music_app.response.TokenResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UserService {
    public String signup(SignupRequest request);
    public TokenResponse login(LoginRequest request, HttpServletResponse response);
    public String logout(HttpServletRequest request, HttpServletResponse response);
    public TokenResponse refreshToken(HttpServletRequest request,
                                      HttpServletResponse response);

    public String verifyEmail(VerifyEmailRequest request);
    public String sendOtp(String email);

    public String forgetPassword(String email,String password);

    public UserDto updateUser(String userId, String firstName, String lastName,
                              String phoneNumber, String address, String city,
                              String zipcode, MultipartFile file)throws IOException;
}
