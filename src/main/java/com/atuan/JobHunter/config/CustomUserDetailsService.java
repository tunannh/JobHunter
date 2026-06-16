package com.atuan.JobHunter.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.atuan.JobHunter.service.UserService;

@Component("userDetailsService")
public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;

    public CustomUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.atuan.JobHunter.domain.User user = userService.getUserByUserName(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }
        // Return UserDetails object (you may need to create a custom implementation or
        // use Spring Security's User class)
        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_USER") // Assuming you have a Role entity with a name field
                .build();
    }

}
