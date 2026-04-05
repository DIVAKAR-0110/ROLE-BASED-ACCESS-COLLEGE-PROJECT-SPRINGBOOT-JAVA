package com.taskmanager.service;

import com.taskmanager.model.AppUser;
import com.taskmanager.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleAuthorityService roleAuthorityService;

    public AppUserDetailsService(UserRepository userRepository, RoleAuthorityService roleAuthorityService) {
        this.userRepository = userRepository;
        this.roleAuthorityService = roleAuthorityService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRoles()
                        .stream()
                        .map(role -> new SimpleGrantedAuthority(roleAuthorityService.toAuthority(role)))
                        .collect(Collectors.toSet()))
                .build();
    }
}
