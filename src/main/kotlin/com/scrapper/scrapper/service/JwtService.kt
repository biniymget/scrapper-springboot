package com.scrapper.scrapper.service

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Base64
import java.util.Date

@Service
class JwtService(
    @Value("JWT_SECRETE") private val jwtToken: String
) {
    private val secreteKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(jwtToken))

    private val accessToken = 15L * 60L * 1000L;
    private val refreshToken = 30L * 24 * 60 * 60L * 1000L;

    private fun generateToken(
        userId: String,
        type: String,
        expiry: Long
    ): String {
        val now = Date();
        val expiryDate = Date(now.time + expiry);
        return Jwts.builder()
            .subject(userId)
            .claim("type", type)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(secreteKey, Jwts.SIG.HS256)
            .compact()
    }

    fun generateAccessToken(userId: String): String {
        return generateToken(userId, "access", accessToken)
    }

    fun generateRefreshToken(userId: String): String {
        return generateToken(userId, "refresh", refreshToken)
    }

    fun validateAccessToken(token: String): Boolean {
        val claims = parseAllClaims(token) ?: return false
        val tokenType = claims["type"] as? String ?: false
        return tokenType == "access";

    }

    fun validateRefreshToken(token: String): Boolean {
        val claims = parseAllClaims(token) ?: return false
        val tokenType = claims["type"] as? String ?: false
        return tokenType == "refresh";

    }

    fun getUserIdFromToken(token: String): String {
        val claims = parseAllClaims(token) ?: throw IllegalArgumentException("Invalid Token")
        return claims.subject
    }

    fun parseAllClaims(token: String): Claims? {
        val rowToken = if (token.startsWith("Bearer ")) {
            token.removePrefix("Bearer ")
        } else token
        return try {
            Jwts.parser()
                .verifyWith(secreteKey)
                .build()
                .parseSignedClaims(rowToken)
                .payload
        } catch (e: Exception) {
            null
        }
    }
}