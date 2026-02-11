package zjc.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
@Slf4j
@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expire}")
    private Long expire;
    @Value("${jwt.header}")
    private String header;

    // 生成JWT秘钥（JJWT0.12+必需，自动处理256位）
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成token：仅存用户名（毕设核心，无需复杂载荷）
     */
//    public String generateToken(String username) {
//        Date expireDate = new Date(System.currentTimeMillis() + expire);
//        return Jwts.builder()
//                .subject(username) // 仅存用户名作为唯一标识
//                .issuedAt(new Date()) // 签发时间
//                .expiration(expireDate) // 过期时间
//                .signWith(getSecretKey(), Jwts.SIG.HS256) // 签名算法
//                .compact();
//    }

    /**
     * 从token中获取用户名
     */
//    public String getUsernameFromToken(String token) {
//        try {
//            Claims claims = Jwts.parser()
//                    .verifyWith(getSecretKey())
//                    .build()
//                    .parseSignedClaims(token)
//                    .getPayload();
//            return claims.getSubject();
//        } catch (Exception e) {
//            log.error("JWT解析失败：{}", e.getMessage());
//            return null;
//        }
//    }

    /**
     * 验证token是否有效（未过期+签名正确）
     */
//    public boolean isTokenValid(String token) {
//        try {
//            Claims claims = Jwts.parser()
//                    .verifyWith(getSecretKey())
//                    .build()
//                    .parseSignedClaims(token)
//                    .getPayload();
//            return !claims.getExpiration().before(new Date());
//        } catch (Exception e) {
//            log.error("JWT验证失败：{}", e.getMessage());
//            return false;
//        }
//    }

    /**
     * 从请求头获取token：前端格式 直接传token 或 Bearer token 都支持（毕设兼容，方便测试）
     */
//    public String getTokenFromRequest(HttpServletRequest request) {
//        String token = request.getHeader(header);
//        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
//            token = token.substring(7); // 截取Bearer前缀
//        }
//        return StringUtils.hasText(token) ? token : null;
//    }



    // 员工：存id+角色列表+权限列表
    public String createUserToken(Long id, String username, List<String> roles, List<String> permissions) {
        return Jwts.builder()
                .subject(username)
                .claim("userid", id)
                .claim("type", "STAFF")
                .claim("roles", String.join(",", roles))
                .claim("permissions", String.join(",", permissions))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // 主人：只存id
    public String createOwnerToken(Long id, String username) {
        return Jwts.builder()
                .subject(username)
                .claim("userid", id)
                .claim("type", "OWNER")
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
