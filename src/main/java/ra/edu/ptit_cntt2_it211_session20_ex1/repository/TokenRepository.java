package ra.edu.ptit_cntt2_it211_session20_ex1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.edu.ptit_cntt2_it211_session20_ex1.model.entity.Token;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String tokenValue);

    List<Token> findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(Long employeeId);
}
