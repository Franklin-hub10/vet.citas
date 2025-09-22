package com.vet.citas.vet.citas.service;

import com.vet.citas.vet.citas.model.Role;
import com.vet.citas.vet.citas.model.User;
import com.vet.citas.vet.citas.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class UserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final UserRepository repo;

    public UserDetailsService(UserRepository repo) { this.repo = repo; }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = repo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No existe usuario con username: " + username));

        Collection<? extends GrantedAuthority> auths =
                u.getRoles().stream()
                        .map(Role::getName) // ADMIN / VET / CLIENT
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                        .collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(
                u.getUsername(), u.getPassword(), auths
        );
    }
}
