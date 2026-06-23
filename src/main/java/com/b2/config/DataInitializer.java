package com.b2.config;

import com.b2.entity.Account;
import com.b2.entity.Artwork;
import com.b2.entity.Role;
import com.b2.repository.AccountRepository;
import com.b2.repository.ArtworkRepository;
import com.b2.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    private final AccountRepository accountRepository;

    private final ArtworkRepository artworkRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        if (roleRepository.count() == 0) {

            Role adminRole = new Role();
            adminRole.setRoleName("ROLE_ADMIN");

            Role artistRole = new Role();
            artistRole.setRoleName("ROLE_ARTIST");

            roleRepository.saveAll(List.of(adminRole, artistRole));

            Account admin = new Account();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setActive(true);
            admin.setRoles(List.of(adminRole));

            Account artist1 = new Account();
            artist1.setUsername("artist1");
            artist1.setPassword(passwordEncoder.encode("123456"));
            artist1.setActive(true);
            artist1.setRoles(List.of(artistRole));

            Account artist2 = new Account();
            artist2.setUsername("artist2");
            artist2.setPassword(passwordEncoder.encode("123456"));
            artist2.setActive(true);
            artist2.setRoles(List.of(artistRole));

            accountRepository.saveAll(List.of(admin, artist1, artist2));

            Artwork artwork1 = new Artwork();
            artwork1.setTitle("Mona Lisa");
            artwork1.setDescription("Famous painting");
            artwork1.setPublished(true);
            artwork1.setOwner(artist1);

            Artwork artwork2 = new Artwork();
            artwork2.setTitle("Secret Draft");
            artwork2.setDescription("Not published");
            artwork2.setPublished(false);
            artwork2.setOwner(artist1);

            Artwork artwork3 = new Artwork();
            artwork3.setTitle("Sunflower");
            artwork3.setDescription("Sunny artwork");
            artwork3.setPublished(true);
            artwork3.setOwner(artist2);

            Artwork artwork4 = new Artwork();
            artwork4.setTitle("Hidden Work");
            artwork4.setDescription("Hidden from others");
            artwork4.setPublished(false);
            artwork4.setOwner(artist2);

            artworkRepository.saveAll(List.of(artwork1, artwork2, artwork3, artwork4));
        }
    }
}

