package ra.edu.ptit_cntt2_it211_session20_ex1.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.entity.Role;

import java.util.List;

@Data
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Username không được để trống")
    private String username;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;

    @NotBlank(message = "SĐT không được để trống")
    private String phone;

    @NotNull(message = "Không được để trống role")
    private List<Role> roles;
}
