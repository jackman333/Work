package zjc.auth.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import zjc.auth.mapper.PetOwnerMapper;
import zjc.auth.service.OwnerUserDetailsService;
import zjc.entity.PetOwner;

import java.util.Collections;
@Service
public class OwnerUserDetailsServiceImpl implements OwnerUserDetailsService {

    @Autowired
    private PetOwnerMapper  petOwnerMapper;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        PetOwner owner = petOwnerMapper.selectByUsername(username);
        if (owner == null)
            throw new UsernameNotFoundException("主人不存在");

        return new org.springframework.security.core.userdetails.User(
                owner.getUsername(),
                owner.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_OWNER"))
        );
    }
}
