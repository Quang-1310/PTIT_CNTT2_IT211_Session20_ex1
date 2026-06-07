package ra.edu.ptit_cntt2_it211_session20_ex1.security.principal;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.entity.Employee;
import ra.edu.ptit_cntt2_it211_session20_ex1.repository.EmployeeRepository;

import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findByUsername(username).orElseThrow(() -> new NoSuchElementException("Không tồn tại nhân viên"));

        return new CustomUserDetails(employee);
    }
}
