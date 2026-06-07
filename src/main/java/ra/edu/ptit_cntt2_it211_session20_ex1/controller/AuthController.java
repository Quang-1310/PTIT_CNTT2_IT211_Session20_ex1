package ra.edu.ptit_cntt2_it211_session20_ex1.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request.LoginRequest;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request.RefreshTokenRequest;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request.RegisterRequest;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.response.AuthResponse;
import ra.edu.ptit_cntt2_it211_session20_ex1.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request
    ){
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ){
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request
    ){
        return ResponseEntity.ok(
                authService.refreshToken(
                        request.getRefreshToken()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestHeader("Authorization") String authHeader
    ){

        String token = authHeader.substring(7);

        authService.logout(token);

        return ResponseEntity.ok("Đăng xuất thành công");
    }
}
