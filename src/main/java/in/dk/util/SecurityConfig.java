package in.dk.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.*;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


import in.dk.Service.UserService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private UserService us;
	
	@Autowired
	private JwtFilter jf;
	
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	    http.csrf().disable()
	        .authorizeHttpRequests()
	        .requestMatchers(
	            "/auth/register",
	            "/auth/login",
	            "/auth/me",
	            "/auth/refresh",
	            "/auth/forgot-password",
	            "/auth/reset-password"
	        ).permitAll()
	        .anyRequest()
	        .authenticated()
	        .and()
	        .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);

	    http.authenticationProvider(authenticationProvider());
	    http.addFilterBefore(jf, UsernamePasswordAuthenticationFilter.class);

	    return http.build();
	}

	
	@Bean
	public DaoAuthenticationProvider authenticationProvider()
	{
		DaoAuthenticationProvider auth=new DaoAuthenticationProvider();
		 auth.setUserDetailsService(us);
	        auth.setPasswordEncoder(pe());
	        return auth;
	    
	}
	@Bean
	public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
	    return http.getSharedObject(AuthenticationManagerBuilder.class)
	            .authenticationProvider(authenticationProvider())
	            .build();
	}
	@Bean
	public PasswordEncoder pe()
	{
		return new BCryptPasswordEncoder();
	}

	
} 