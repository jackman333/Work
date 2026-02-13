package zjc.filter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import zjc.utils.JwtUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class JwtTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;
//    @Autowired
//    private UserDetailsService userDetailsService;
//    @Autowired
//    private OwnerUserDetailsServiceImpl ownerService;

    @Data
    @AllArgsConstructor
    public static class UserAuthDetails {
        private String type;   // STAFF/OWNER
        private Long userid;   // 登录用户的ID
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//        // 1. 从请求头获取token
//        String token = jwtUtil.getTokenFromRequest(request);
//        // 2. token有效 且 未认证
//        if (token != null && jwtUtil.isTokenValid(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
//            // 3. 从token获取用户名，查用户信息
//            String username = jwtUtil.getUsernameFromToken(token);
//            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
//            // 4. 封装认证对象，存入SecurityContext（SpringSecurity全局上下文）
//            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
//                    userDetails, null, userDetails.getAuthorities()
//            );
//            SecurityContextHolder.getContext().setAuthentication(authToken);
//        }
//        // 5. 继续执行过滤器链
//        filterChain.doFilter(request, response);


        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            // token有效 且 未认证
            if (token != null && jwtUtil.isTokenValid(token) && SecurityContextHolder.getContext().getAuthentication() == null){
                Claims claims = jwtUtil.parse(token);

                String type = claims.get("type", String.class);
                Long userid = claims.get("userid", Long.class);

                String username = claims.getSubject();

                List<GrantedAuthority> authorities = new ArrayList<>();

                try {
                    if ("STAFF".equals(type)) {
                        // 员工：从Token还原权限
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
                        // 主人：固定角色
                        authorities.add(new SimpleGrantedAuthority("ROLE_OWNER"));
                    }

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);
                    auth.setDetails(new UserAuthDetails(type, userid)); // 存入角色类型和当前登录用户ID
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
                catch (Exception e) {
                    throw new RuntimeException("权限错误");
                }
            }
            else {
                log.error("token无效");
                throw new RuntimeException("token无效");
            }
        }
        filterChain.doFilter(request, response);
    }
}
