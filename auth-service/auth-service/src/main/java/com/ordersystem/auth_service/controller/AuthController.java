package com.ordersystem.auth_service.controller;

import java.util.Collections;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ordersystem.auth_service.entity.User;
import com.ordersystem.auth_service.model.LoginCreds;
import com.ordersystem.auth_service.repository.UserRepo;
import com.ordersystem.auth_service.security.JWTUtil;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	@Autowired
	private UserRepo userRepo;

	@Autowired
	private JWTUtil jwtUtil;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@PostMapping("/register")
	public Map<String, Object> registerHandler(@RequestBody User user){
		String encodedPass = passwordEncoder.encode(user.getPassword());
		user.setPassword(encodedPass);
		user.setRole("USER");
		user = userRepo.save(user);

		String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
		return Collections.singletonMap("jwt-token", token);
	}

	@PostMapping("/login")
	public Map<String, Object> loginHandler(@RequestBody LoginCreds body){
		try {
			UsernamePasswordAuthenticationToken authInputToken =
					new UsernamePasswordAuthenticationToken(body.getUsername(), body.getPassword());
			authenticationManager.authenticate(authInputToken);
			 User user = userRepo.findByUsername(body.getUsername())
		                .orElseThrow();
			String token = jwtUtil.generateToken(body.getUsername(), user.getRole());
			return Collections.singletonMap("jwt-token", token);

		}catch(AuthenticationException authExc) {
			throw new RuntimeException("Invalid username/password.");
		}
	}
}
