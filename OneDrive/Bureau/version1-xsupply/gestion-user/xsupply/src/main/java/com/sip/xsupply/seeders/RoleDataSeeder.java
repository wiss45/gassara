package com.sip.xsupply.seeders;

import com.sip.xsupply.role.Role;
import com.sip.xsupply.role.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class RoleDataSeeder {
    private final RoleRepository roleRepository;

    @Bean
    public CommandLineRunner seedRoles() {
        return args -> {
            String[] roles = {"ADMIN","FOURNISSEUR","CLIENT","AGENT"};
            for (String role : roles) {
                roleRepository.findByName(role).orElseGet(() -> roleRepository.save(Role.builder().name(role).build()));
            }
        };
    }
}
