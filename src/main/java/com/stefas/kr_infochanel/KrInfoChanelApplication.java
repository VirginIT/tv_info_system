package com.stefas.kr_infochanel;

import com.stefas.kr_infochanel.model.Role;
import com.stefas.kr_infochanel.model.User;
import com.stefas.kr_infochanel.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class KrInfoChanelApplication {

    public static void main(String[] args) {
        SpringApplication.run(KrInfoChanelApplication.class, args);
    }

    @Bean
    CommandLineRunner initDefaultAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> userRepository.findByUsernameIgnoreCase("admin")
                .or(() -> userRepository.findByEmailIgnoreCase("admin@channel.local"))
                .ifPresentOrElse(user -> {}, () -> {
                    User admin = new User();
                    admin.setUsername("admin");
                    admin.setEmail("admin@channel.local");
                    admin.setFullName("Главный администратор");
                    admin.setRole(Role.ADMIN);
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    userRepository.save(admin);
                });
    }
}
