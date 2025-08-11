package in.dk.Service;

import org.springframework.beans.factory.annotation.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.*;

import in.dk.Repository.UserRepo;

@Service
public class UserService implements UserDetailsService{

	@Autowired
	private UserRepo ur;

	@Override
	public UserDetails loadUserByUsername(String email)throws UsernameNotFoundException
	{
		return ur.findByEmail(email);
				
	}
	
	
}
