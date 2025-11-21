package com.faisal.controller;
import com.faisal.domain.USER_ROLE;
import com.faisal.model.User;
import com.faisal.model.VerificationCode;
import com.faisal.repository.UserRepository;
import com.faisal.request.LoginRequest;
import com.faisal.response.ApiResponse;
import com.faisal.response.AuthResponse;
import com.faisal.response.SignupRequest;
import com.faisal.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> createUserHandler(@RequestBody SignupRequest req) throws Exception {
         String jwt = authService.createUser(req);
         AuthResponse authResponse = new AuthResponse();
         authResponse.setJwtToken(jwt);
         authResponse.setMessage("Register Success");
         authResponse.setRole(USER_ROLE.ROLE_CUSTOMER);

         return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/sent/login-signup-otp")
    public ResponseEntity<ApiResponse> sendOtpHandler(@RequestBody VerificationCode req) throws Exception {
        authService.sentLoginOtp(req.getEmail());
        ApiResponse response = new ApiResponse();
        response.setMessage("OTP sent successfully..");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginHandler (@RequestBody LoginRequest req) {
        AuthResponse authResponse = authService.signIn(req);
        return ResponseEntity.ok(authResponse);
    }
}
