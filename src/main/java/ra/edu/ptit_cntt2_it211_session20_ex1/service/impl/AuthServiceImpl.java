package ra.edu.ptit_cntt2_it211_session20_ex1.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request.RegisterRequest;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.entity.Employee;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request.LoginRequest;

import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.response.AuthResponse;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.entity.Token;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.entity.TokenType;
import ra.edu.ptit_cntt2_it211_session20_ex1.repository.EmployeeRepository;
import ra.edu.ptit_cntt2_it211_session20_ex1.repository.TokenRepository;
import ra.edu.ptit_cntt2_it211_session20_ex1.security.jwt.JwtProvider;
import ra.edu.ptit_cntt2_it211_session20_ex1.security.principal.CustomUserDetails;
import ra.edu.ptit_cntt2_it211_session20_ex1.security.principal.CustomUserDetailsService;
import ra.edu.ptit_cntt2_it211_session20_ex1.service.AuthService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final TokenRepository tokenRepository;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public String register(RegisterRequest request) {

        if (employeeRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username đã tồn tại");
        }

        Employee employee = Employee.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .roles(request.getRoles())
                .active(true)
                .build();

        employeeRepository.save(employee);

        return "Đăng ký tài khoản thành công!";
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );

        String accessToken =
                jwtProvider.generateAccessToken(authentication);

        String refreshToken =
                jwtProvider.generateRefreshToken(authentication);

        Employee employee = employeeRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        saveToken(
                employee,
                accessToken,
                TokenType.ACCESS
        );

        saveToken(
                employee,
                refreshToken,
                TokenType.REFRESH
        );

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {

        Token token = tokenRepository
                .findByTokenValue(refreshToken)
                .orElseThrow(() ->
                        new RuntimeException("Refresh token không tồn tại"));

        if (token.isExpired() || token.isRevoked()) {
            throw new RuntimeException("Refresh token đã bị thu hồi");
        }

        jwtProvider.validateToken(refreshToken);

        Employee employee = token.getEmployee();

        CustomUserDetails userDetails =
                (CustomUserDetails) customUserDetailsService
                        .loadUserByUsername(employee.getUsername());

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        String newAccessToken =
                jwtProvider.generateAccessToken(authentication);

        saveToken(
                employee,
                newAccessToken,
                TokenType.ACCESS
        );

        return new AuthResponse(
                newAccessToken,
                refreshToken
        );
    }

    @Override
    public void logout(String accessToken) {

        String username =
                jwtProvider.getEmailFromJwt(accessToken);

        Employee employee =
                employeeRepository
                        .findByUsername(username)
                        .orElseThrow();

        List<Token> validTokens =
                tokenRepository
                        .findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(
                                employee.getId()
                        );

        validTokens.stream()
                .forEach(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });

        tokenRepository.saveAll(validTokens);

        SecurityContextHolder.clearContext();
    }

    private void saveToken(
            Employee employee,
            String tokenValue,
            TokenType tokenType
    ) {

        Token token = Token.builder()
                .tokenValue(tokenValue)
                .tokenType(tokenType)
                .revoked(false)
                .expired(false)
                .employee(employee)
                .build();

        tokenRepository.save(token);
    }
}
