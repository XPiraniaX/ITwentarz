package pl.infpol.ewidencja;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** W testach baza jest czyszczona i budowana od nowa przy starcie. */
@Configuration
@Profile("test")
class KonfiguracjaTestow {

    @Bean
    FlywayMigrationStrategy czystaBazaPrzyStarcie() {
        return flyway -> {
            flyway.clean();
            flyway.migrate();
        };
    }
}
