package com.ordersystem.auth_service.service;

import java.util.Collections;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ordersystem.auth_service.entity.User;
import com.ordersystem.auth_service.repository.UserRepo;

@Service
public class MyUserDetailService implements UserDetailsService{

	@Autowired
	private UserRepo userRepo;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
		Optional<User> userRes = userRepo.findByUsername(username);

		if(userRes.isEmpty())
			throw new UsernameNotFoundException("No user found with this username" + username);
		User user = userRes.get();
		return new org.springframework.security.core.userdetails.User(
				username,
				user.getPassword(),
				Collections.singletonList(
						new SimpleGrantedAuthority("ROLE_USER")
				)
		);
	}
}
