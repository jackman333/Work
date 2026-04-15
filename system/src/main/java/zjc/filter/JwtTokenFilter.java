package zjc.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import zjc.result.Result;
import zjc.utils.JwtUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class JwtTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Data
    @AllArgsConstructor
    public static class UserAuthDetails {
        private String type;   // STAFF/OWNER
        private Long userid;   // 登录用户的ID
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        
        // 如果没有 Authorization 头，继续执行（SecurityConfig 会根据配置决定是否需要认证）
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        
        if (token == null || token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtUtil.parse(token);
            //验证Token是否未过期
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }
            //获取用户信息
            String type = claims.get("type", String.class);
            Long userid = claims.get("userid", Long.class);
            String username = claims.getSubject();

            List<GrantedAuthority> authorities = new ArrayList<>();
            //获取权限码和角色
            if ("STAFF".equals(type)) {
                String permStr = claims.get("permissions", String.class);
                String roleStr = claims.get("roles", String.class);

                if (roleStr != null) {
                    Arrays.stream(roleStr.split(","))
                            .forEach(r -> authorities.add(new SimpleGrantedAuthority(r)));
                }
                if (permStr != null) {
                    Arrays.stream(permStr.split(","))
                            .forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
                }
            } else {
                authorities.add(new SimpleGrantedAuthority("ROLE_OWNER"));
            }
            //创建认证对象
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
            //设置认证对象
            auth.setDetails(new UserAuthDetails(type, userid));
            SecurityContextHolder.getContext().setAuthentication(auth);
            
            log.debug("Token验证成功: username={}, type={}", username, type);

        } catch (ExpiredJwtException e) {
            log.warn("Token已过期: {}", e.getMessage());
            writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token已过期，请重新登录");
            return;
        } catch (JwtException e) {
            log.warn("Token无效: {}", e.getMessage());
            writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token无效，请重新登录");
            return;
        } catch (Exception e) {
            log.error("Token解析异常: {}", e.getMessage());
            writeErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "认证处理异常");
            return;
        }

        filterChain.doFilter(request, response);
    }
    /*
    * 错误响应处理
     */
    private void writeErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Result<Void> result = Result.fail(status, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
