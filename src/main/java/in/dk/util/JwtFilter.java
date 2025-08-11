package in.dk.util;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import in.dk.Service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {
	
	@Autowired
	private JwtUtil jf;
	
	@Autowired
	private UserService us;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		String header=request.getHeader("Authentication");
		if(header!=null && header.startsWith("Bearer "))
		{
			String token=header.substring(7);
			String email=jf.extractEmail(token);
			
			if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null)
			{
				UserDetails ud= us.loadUserByUsername(email);
				if(jf.validateToken(token,ud))
				{
					UsernamePasswordAuthenticationToken au=new UsernamePasswordAuthenticationToken(ud,null,ud.getAuthorities());
					SecurityContextHolder.getContext().setAuthentication(au);
				}
			}
		}
		filterChain.doFilter(request,response);
	}
}
