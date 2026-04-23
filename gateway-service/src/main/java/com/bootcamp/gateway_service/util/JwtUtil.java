package com.bootcamp.gateway_service.util;

// Mengimpor class Claims dari JJWT untuk mengakses payload token (data di dalam token)

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component  // Membuat class ini sebagai Spring Bean, bisa di @Autowired di mana saja
public class JwtUtil {

    @Value("${jwt.secret}")  // Membaca nilai dari application.yml: jwt.secret
    private String secret;    // Kunci rahasia untuk menandatangani token

    @Value("${jwt.expiration}")  // Membaca nilai dari application.yml: jwt.expiration
    private Long expiration;      // Masa berlaku token dalam milidetik

    // Method untuk mengubah string secret menjadi SecretKey object (format yang dimengerti JJWT)
    private SecretKey getSigningKey() {
        // Keys.hmacShaKeyFor() mengubah byte array menjadi kunci HMAC-SHA
        // secret.getBytes(StandardCharsets.UTF_8) mengubah string secret ke byte array dengan encoding UTF-8
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // Extract Email (subject) dari token
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();  // parseClaims() mengambil semua data, getSubject() mengambil nilai "sub"
    }

    // Extract userId dari token (mengambil custom claim "userId")
    public Long extractUserId(String token) {
        Claims claims = parseClaims(token);  // Dapatkan semua claims dari token
        Object userId = claims.get("idUser");  // Ambil nilai dari custom claim "userId" (bisa berupa Integer atau Long)

        // JJWT kadang mengembalikan Integer untuk angka kecil, perlu dikonversi ke Long
        if (userId instanceof Integer) {  // Jika value adalah Integer
            return ((Integer) userId).longValue();  // Konversi ke Long
        } else if (userId instanceof Long) {  // Jika value adalah Long
            return (Long) userId;  // Langsung return
        }
        return null;  // Jika tidak ada atau tipe tidak dikenal
    }

    // Validasi apakah token masih valid (tidak rusak, signature cocok, belum expired)
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Cek apakah token sudah expired
    public boolean isTokenExpired(String token) {
        return parseClaims(token).getExpiration().before(new Date());
    }

    // Method private untuk mem-parsing token dan mengambil semua claims (isi token)
    private Claims parseClaims(String token) {
        return Jwts.parser()  // Memulai parser
                .verifyWith(getSigningKey())  // Set kunci untuk verifikasi signature
                .build()  // Build parser
                .parseSignedClaims(token)  // Parse token → mendapatkan Jws<Claims>
                .getPayload();  // Ambil bagian payload (data) dari token
    }
}