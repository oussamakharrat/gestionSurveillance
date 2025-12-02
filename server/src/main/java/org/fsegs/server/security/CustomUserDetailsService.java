package org.fsegs.server.security;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.repository.EnseignantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Enseignant enseignant = enseignantRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Determine role based on the role field or email domain
        String role = enseignant.getRole() != null ? enseignant.getRole() :
                     (enseignant.getEmail().contains("@admin.university.edu") ? "ADMIN" : "PROFESSOR");

        return User.builder()
                .username(enseignant.getEmail())
                .password(enseignant.getPassword())
                .roles(role)
                .build();
    }
}