package com.kundan.music_app.services.serviceImpl;

import com.cloudinary.Cloudinary;
import com.kundan.music_app.dtos.UserDto;
import com.kundan.music_app.entity.RefreshToken;
import com.kundan.music_app.entity.Role;
import com.kundan.music_app.entity.User;
import com.kundan.music_app.entity.VerificationEmail;
import com.kundan.music_app.exception.ResourceNotFoundException;
import com.kundan.music_app.mapper.UserMapper;

import com.kundan.music_app.repository.RefreshTokenRepository;
import com.kundan.music_app.repository.RoleRepository;
import com.kundan.music_app.repository.UserRepository;
import com.kundan.music_app.repository.VerificationEmailRepository;
import com.kundan.music_app.request.LoginRequest;
import com.kundan.music_app.request.SignupRequest;
import com.kundan.music_app.request.VerifyEmailRequest;
import com.kundan.music_app.response.TokenResponse;
import com.kundan.music_app.security.CookieService;
import com.kundan.music_app.security.JwtService;
import com.kundan.music_app.services.service.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CookieService cookieService;
    private final RoleRepository roleRepository;
    private final Cloudinary cloudinary;
    private final VerificationEmailRepository verificationEmailRepository;
    private final EmailService emailService;


    @Override
    public String signup(SignupRequest request) {

        String email = request.getEmail();
        String password = request.getPassword();
        String firstName=request.getFirstName();
        String lastName= request.getLastName();

        if(userRepository.existsByEmail(email)){
            throw new ResourceNotFoundException("Email Already Exists");
        }

        if (email == null || email.isBlank() || password == null || password.isBlank()
                || firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new ResourceNotFoundException("All fields are required");
        }

        User user = new User();

        long userCount = userRepository.count();

        Role role;

        if (userCount == 0) {
            // First user → ADMIN
            role = roleRepository.findByName("ROLE_ADMIN")
                    .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));
        } else {
            // Others → USER
            role = roleRepository.findByName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));
        }

        user.setRoles(new HashSet<>(Collections.singletonList(role)));

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));

        userRepository.save(user);

        return "Signup successfully...";
    }

    @Override
    public String verifyEmail(VerifyEmailRequest request) {

        String email=request.getEmail();

        String otp=request.getOtp();

        VerificationEmail ve = verificationEmailRepository.findByEmail(email);

        if (ve == null) {
            throw new RuntimeException("Please verify email first...");
        }

        String otp1 = ve.getOtp();

        if (otp == null) {
            throw new RuntimeException("Please enter your Otp");
        }

        if(ve.getExpiryDateTime().isBefore(LocalDateTime.now())){
            throw new RuntimeException("Otp is expired");
        }

        if (!otp.equals(otp1)) {
            throw  new ResourceNotFoundException("Otp mismatch");
        }

        return "Email verified successfully";
    }

    @Override
    public String sendOtp(String email) {

        SecureRandom random = new SecureRandom();
        String otp=String.format("%06d", random.nextInt(1000000));

        VerificationEmail ve = verificationEmailRepository.findByEmail(email);

        if(ve == null){
            ve = new VerificationEmail();
            ve.setOtp(otp);
            ve.setExpiryDateTime(LocalDateTime.now().plusMinutes(5));
            ve.setEmail(email);
            verificationEmailRepository.save(ve);
        }else {
            ve.setOtp(otp);
            ve.setEmail(email);
            ve.setExpiryDateTime(LocalDateTime.now().plusMinutes(5));
            verificationEmailRepository.save(ve);
        }

        String subject="Your OTP Code – Verification Required";

        String text = """
         Hi ,

         Your One-Time Password (OTP) for verification is:
         %s
        This OTP is valid for %d minutes only.

        Do not share this OTP with anyone for security reasons.

        If you did not request this, please ignore this email.

        Best regards,  
        Team Ekart
        """.formatted( otp, 5);

        emailService.sendEmail(email,subject,text);

        return "otp sent successfully";
    }

    @Override
    public TokenResponse login(LoginRequest request, HttpServletResponse response) {

        Authentication authentication=authenticate(request);
        User user=userRepository.findByEmail(request.getEmail())
                .orElseThrow(()->new BadCredentialsException("In valid username or password"));
        if(!user.isEnable()){
            throw  new DisabledException("User is disabled");
        }

        String jti= UUID.randomUUID().toString();

        var refreshToken1= RefreshToken.builder()
                .jti(jti)
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSeconds()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken1);

        String accessToken=jwtService.generateAccessToken(user);
        String refreshToken=jwtService.generateRefreshToken(user,jti);

        cookieService.attachRefreshCookie(response,refreshToken,
                (int)jwtService.getRefreshTtlSeconds());

        cookieService.addNoStoreHeaders(response);

        UserDto userDto= UserMapper.toDto(user);

        TokenResponse tokenResponse=new TokenResponse();

        tokenResponse.setAccessToken(accessToken);
        tokenResponse.setExpiresIn(jwtService.getAccessTtlSeconds());
        tokenResponse.setUser(userDto);
        tokenResponse.setTokenType("Bearer");
        return tokenResponse;
    }

    @Override
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        readRefreshTokenFromRequest(request).ifPresent(token->{
            try{
                if(jwtService.isRefreshToken(token)){
                    String jti=jwtService.getJti(token);
                    refreshTokenRepository.findByJti(jti).ifPresent(rt->{
                        rt.setRevoked(true);
                        refreshTokenRepository.save(rt);
                    });
                }
            }catch(JwtException e){

            }
        });

        cookieService.clearRefreshCookie(response);
        cookieService.addNoStoreHeaders(response);
        SecurityContextHolder.clearContext();
        return "logout successfully...";
    }

    @Override
    public TokenResponse refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken=readRefreshTokenFromRequest(request)
                .orElseThrow(()-> new BadCredentialsException("Refresh token is missing"));

        if(!jwtService.isRefreshToken(refreshToken)){
            throw new BadCredentialsException("Invalid Refresh token type");
        }

        String jti=jwtService.getJti(refreshToken);
        String userId=jwtService.getUserId(refreshToken);

        RefreshToken storedRefreshToken=refreshTokenRepository.findByJti(jti)
                .orElseThrow(()-> new ResourceNotFoundException("not found refresh token"));

        if(storedRefreshToken.isRevoked()){
            throw new BadCredentialsException("refresh token is revoked");
        }

        if(storedRefreshToken.getExpiresAt().isBefore(Instant.now())){
            throw new BadCredentialsException("refresh token is expired");
        }

        UUID userUUID = UUID.fromString(userId);

        if (!storedRefreshToken.getUser().getId().equals(userUUID)) {
            throw new BadCredentialsException("refresh token is not belong to this user");
        }

//        refresh token rotate
        storedRefreshToken.setRevoked(true);
        String newJti= UUID.randomUUID().toString();
        storedRefreshToken.setReplaceByToken(newJti);
        refreshTokenRepository.save(storedRefreshToken);

        User user=storedRefreshToken.getUser();
        var newRefreshTokenOb=RefreshToken.builder()
                .jti(newJti)
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSeconds()))
                .revoked(false)
                .build();

        refreshTokenRepository.save(newRefreshTokenOb);
        String newAccessToken=jwtService.generateAccessToken(user);
        String newRefreshToken=jwtService.generateRefreshToken(user,newRefreshTokenOb.getJti());
        cookieService.attachRefreshCookie(response,newRefreshToken,(int)jwtService.getRefreshTtlSeconds());
        cookieService.addNoStoreHeaders(response);

        UserDto userDto= UserMapper.toDto(user);

        TokenResponse tokenResponse=new TokenResponse();
        tokenResponse.setAccessToken(newAccessToken);
        tokenResponse.setTokenType("Bearer");
        tokenResponse.setUser(userDto);
        return tokenResponse;
    }


    private Optional<String> readRefreshTokenFromRequest(HttpServletRequest request){

//        1. prefer read refresh token from cookie

        if(request.getCookies()!=null){
            for (Cookie cookie : request.getCookies()) {
                if (cookieService.getCookieName().equals(cookie.getName())) {
                    return Optional.of(cookie.getValue());
                }
            }
        }

//        3. custom header
        String refreshHader=request.getHeader("X-Refresh-Token");
        if(refreshHader!=null && !refreshHader.isBlank()){
            return Optional.of(refreshHader.trim());
        }

//        4. authorization
        String authHeader=request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null &&
                authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {

            String token = authHeader.substring(7).trim();
            if(!token.isEmpty()){
                try{
                    if(jwtService.isRefreshToken(token)){
                        return Optional.of(token);
                    }
                }catch (Exception ignored){

                }
            }
            return Optional.of(token);
        }
        return Optional.empty();
    }


    @Override
    public String forgetPassword(String email,String password) {

        User user = userRepository.findByEmail(email).orElseThrow(
                ()-> new ResourceNotFoundException("User not found with this email "+email)
        );

        String password1= passwordEncoder.encode(password);

        user.setPassword(password1);

        userRepository.save(user);

        String userName=user.getFirstName()+" "+user.getLastName();

        String subject = "Password Reset Successful";

        String text = """
            Dear %s,

            Your password has been successfully reset.

            If you requested this change, you can now log in using your new password.

            If you did NOT request this, please contact our support team immediately or reset your password again to secure your account.

            For security reasons, never share your password with anyone.

            Best Regards,  
            Ekart Team
            """.formatted(userName);

        emailService.sendEmail(email, subject, text);
        return "password reset successfully";
    }

    @Override
    public UserDto updateUser(String userId, String firstName, String lastName,
                              String phoneNumber, String address, String city,
                              String zipcode, MultipartFile file)throws IOException {

        User user =userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("user not found"));
        String image= null;
        String publicId = null;

        if (file != null && !file.isEmpty()) {

            if(user.getProfilePicPublicId()!=null){
                cloudinary.uploader().destroy(user.getProfilePicPublicId(),Map.of());

            }

            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    Map.of("folder", "ekart_profiles")
            );

            image = uploadResult.get("secure_url").toString();
            publicId = uploadResult.get("public_id").toString();
        }


        if(firstName!=null && !firstName.isBlank()){
            user.setFirstName(firstName);
        }

        if(lastName!=null && !lastName.isBlank()){
            user.setLastName(lastName);
        }

        if(phoneNumber!=null && !phoneNumber.isBlank()){
            user.setPhoneNumber(phoneNumber);
        }

        if(address!=null && !address.isBlank()){
            user.setAddress(address);
        }

        if(city!=null && !city.isBlank()){
            user.setCity(city);
        }

        if(zipcode!=null && !zipcode.isBlank()){
            user.setZipcode(zipcode);
        }
        if(image!=null && !image.isBlank()){
            user.setProfilePic(image);
        }
        if(publicId!=null && !publicId.isBlank()){
            user.setProfilePicPublicId(publicId);
        }

        User updatedUser=userRepository.save(user);

        return UserMapper.toDto(updatedUser);
    }


    private Authentication authenticate(LoginRequest loginRequest) {
        try {

            return authenticationManager.authenticate
                    (new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),
                            loginRequest.getPassword()));

        } catch (Exception e) {
            throw new BadCredentialsException("Invalid Username or Password !!");
        }
    }

}
