package in.dk.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import in.dk.Entity.User;

public interface UserRepo extends JpaRepository<User,Integer> {
	
	public User findByEmail(String email);

}
