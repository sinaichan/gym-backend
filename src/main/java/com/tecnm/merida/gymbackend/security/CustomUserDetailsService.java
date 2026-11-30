package com.tecnm.merida.gymbackend.security;

import com.tecnm.merida.gymbackend.persistence.entity.Miembro;
import com.tecnm.merida.gymbackend.persistence.repository.MiembroRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final MiembroRepository miembroRepository;

    public CustomUserDetailsService(MiembroRepository miembroRepository) {
        this.miembroRepository = miembroRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Miembro miembro = miembroRepository.findByCorreo(username)
                .orElseThrow(() -> new UsernameNotFoundException("Member not found: " + username));

        return User.builder()
                .username(miembro.getCorreo())
                .password(miembro.getPassword())
                .disabled(!Boolean.TRUE.equals(miembro.getActivo()))
                .roles("USER")
                .build();
    }
}