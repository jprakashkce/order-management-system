package com.ordersystem.api_gateway.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter{

	@Autowired
	private JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException{
		String authHeader = request.getHeader("Authorization");
		if(authHeader != null && !authHeader.isBlank() && authHeader.startsWith("Bearer ")) {
			String jwt = authHeader.substring(7);
			if(jwt == null || jwt.isBlank()) {
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token");
				return;
			}else {
				try {

					DecodedJWT decodedJWT = jwtUtil.validateTokenAndRetrieveSubject(jwt);
					String username = decodedJWT.getClaim("username").asString();
					String role = decodedJWT.getClaim("role").asString();

					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
					                username,
					                null,
					                Collections.singletonList(
				                            new SimpleGrantedAuthority("ROLE_" + role)
				                    )
					        );
					SecurityContextHolder.getContext().setAuthentication(authentication);
					System.out.println("Authenticated user: " + username);
					System.out.println("Authenticated user ROLE: " + role);

				}catch(JWTVerificationException exc) {
					response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token");
					return;
				}
			}
		}else {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authorization header missing");
            return;
		}
		filterChain.doFilter(request, response);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {

	    String path = request.getServletPath();

	    return path.equals("/api/auth/login")
	            || path.equals("/api/auth/register");
	}

}
