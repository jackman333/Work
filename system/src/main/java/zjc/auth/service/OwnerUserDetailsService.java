package zjc.auth.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
/*
自定义一个UserDetailsService
 */
public interface OwnerUserDetailsService{
    UserDetails loadUserByUsername(String username)throws UsernameNotFoundException;
}
