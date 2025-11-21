package com.faisal.service;

import com.faisal.request.LoginRequest;
import com.faisal.response.AuthResponse;
import com.faisal.response.SignupRequest;

public interface AuthService {

    String createUser(SignupRequest request) throws Exception;

    AuthResponse signIn(LoginRequest request);

    void sentLoginOtp(String email) throws Exception;

}
