package com.ordersystem.auth_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ordersystem.auth_service.entity.User;

@Repository
public interface UserRepo extends JpaRepository<User, UUID>{
	public Optional<User> findByUsername(String username);

}
