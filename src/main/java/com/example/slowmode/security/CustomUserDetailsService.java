package com.example.slowmode.security;

import com.example.slowmode.domain.User;
import com.example.slowmode.repository.UserRepository;
import com.example.slowmode.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new UsernameNotFoundException(username);
        }

        Set<GrantedAuthority> authorities = Set.of(
                SecurityUtils.convertToAuthority("ROLE_" + user.getRole().name())
        );

        return UserPrincipal.builder()
                .username(user.getUsername())
                .id(user.getId())
                .password(user.getPassword())
                .authorities(authorities)
                .user(user)
                .build();
    }
}
