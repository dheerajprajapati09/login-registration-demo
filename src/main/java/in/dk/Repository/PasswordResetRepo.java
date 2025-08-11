package in.dk.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.dk.Entity.PasswordReset;

public interface PasswordResetRepo extends JpaRepository<PasswordReset,Long>{
	
	Optional<PasswordReset> findByToken(String token);

}
