package com.ordersystem.api_gateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

@Component
public class JwtUtil {

	@Value("${jwt_secret}")
	private String secret;

	public DecodedJWT validateTokenAndRetrieveSubject(String token) throws JWTVerificationException{
		JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
				.withSubject("User Details")
				.withIssuer("JOB TRACKER APPLICATION")
				.build();

		DecodedJWT jwt = verifier.verify(token);
		return jwt;
	}

}
