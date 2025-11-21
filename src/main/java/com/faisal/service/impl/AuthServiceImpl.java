package com.faisal.service.impl;
import com.faisal.config.JwtProvider;
import com.faisal.domain.USER_ROLE;
import com.faisal.model.Cart;
import com.faisal.model.User;
import com.faisal.model.VerificationCode;
import com.faisal.repository.CartRepository;
import com.faisal.repository.UserRepository;
import com.faisal.repository.VerificationCodeRepository;
import com.faisal.request.LoginRequest;
import com.faisal.response.AuthResponse;
import com.faisal.response.SignupRequest;
import com.faisal.service.AuthService;
import com.faisal.service.EmailService;
import com.faisal.utils.OtpUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CartRepository cartRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final JwtProvider jwtProvider;
    private final EmailService emailService;
    private final CustomUserServiceImpl customUserService;

    @Override
    public String createUser(SignupRequest request) throws Exception {

        VerificationCode verificationCode = verificationCodeRepository.findByEmail(request.getEmail());

        if(verificationCode == null || !verificationCode.getOtp().equals(request.getOtp()) ) {
            throw new Exception("Wrong OTP...");
        }

        User user = userRepository.findByEmail(request.getEmail());

        if (user == null) {
            User createNewUser = new User();
            createNewUser.setEmail(request.getEmail());
            createNewUser.setFullName(request.getFullName());
            createNewUser.setRole(USER_ROLE.ROLE_CUSTOMER);
            createNewUser.setMobile("01622003527");
            createNewUser.setPassword(passwordEncoder.encode(request.getOtp()));

            user = userRepository.save(createNewUser);

            Cart cart = new Cart();
            cart.setUser(user);
            cartRepository.save(cart);
        }
       List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(USER_ROLE.ROLE_CUSTOMER.toString()));

        Authentication authentication = new UsernamePasswordAuthenticationToken(request.getEmail(),null,
                authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return jwtProvider.generateToken(authentication);
    }

    @Override
    public AuthResponse signIn(LoginRequest request) {
      String email = request.getEmail();
      String otp = request.getOtp();
      Authentication authentication = authenticateUser(email,otp);

      SecurityContextHolder.getContext().setAuthentication(authentication);

      String token = jwtProvider.generateToken(authentication);

      AuthResponse authResponse = new AuthResponse();
      authResponse.setJwtToken(token);
      authResponse.setMessage("Login Success");

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String roleName = authorities.isEmpty()?null:authorities.iterator().next().getAuthority();

        authResponse.setRole(USER_ROLE.valueOf(roleName));
        return authResponse;
    }

    private Authentication authenticateUser(String email, String otp) {
        UserDetails userDetails = customUserService.loadUserByUsername(email);
        if(userDetails == null) {
            throw new BadCredentialsException("Invalid Email and Password...");
        }
        VerificationCode verificationCode = verificationCodeRepository.findByEmail(email);
        if(verificationCode == null || !verificationCode.getOtp().equals(otp)) {
            throw new BadCredentialsException("Invalid OTP...");
        }
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    @Override
    public void sentLoginOtp(String email) throws Exception {
        String SIGNING_PREFIX = "signin_";
        if(email.startsWith(SIGNING_PREFIX)) {
            email = email.substring(SIGNING_PREFIX.length());

            User user = userRepository.findByEmail(email);
            if (user==null) {
                throw new Exception("user not exist with provided email");
            }
        }
        verificationCodeRepository.deleteByEmail(email);  // deletes all old OTPs for this email use Transactional

        String otp = OtpUtil.generateOtp();

        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setOtp(otp);
        verificationCode.setEmail(email);

        verificationCodeRepository.save(verificationCode);


        String subject = "Hello Dear, Here is the login/signup OTP";
        String text = "Your Login/Signup OTP is - " + otp;
        emailService.sendVerificationOtpEmail(email,otp,subject,text);
    }

}
