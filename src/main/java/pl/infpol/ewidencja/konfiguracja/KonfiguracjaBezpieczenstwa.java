package pl.infpol.ewidencja.konfiguracja;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Clock;

/** Jedna rola: Administrator. Login i hasło są w application.properties. */
@Configuration
public class KonfiguracjaBezpieczenstwa {

    @Bean
    SecurityFilterChain filtry(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/css/**", "/logowanie").permitAll()
                        .anyRequest().hasRole("ADMIN"))
                .formLogin(f -> f
                        .loginPage("/logowanie")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/logowanie?blad"))
                .logout(l -> l
                        .logoutUrl("/wyloguj")
                        .logoutSuccessUrl("/logowanie?wylogowano"));
        return http.build();
    }

    @Bean
    UserDetailsService administrator(@Value("${ewidencja.admin.login}") String login,
                                     @Value("${ewidencja.admin.haslo}") String haslo,
                                     PasswordEncoder koder) {
        return new InMemoryUserDetailsManager(
                User.withUsername(login).password(koder.encode(haslo)).roles("ADMIN").build());
    }

    @Bean
    PasswordEncoder koderHasel() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    Clock zegar() {
        return Clock.systemDefaultZone();
    }
}
