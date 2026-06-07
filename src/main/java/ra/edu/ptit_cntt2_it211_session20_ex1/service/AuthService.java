package ra.edu.ptit_cntt2_it211_session20_ex1.service;

import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request.LoginRequest;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request.RegisterRequest;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.response.AuthResponse;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.entity.Employee;

public interface AuthService {
    String register(RegisterRequest request);
    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String refreshToken);
    void logout(String accessToken);
}
