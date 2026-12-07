package tms;

import jakarta.persistence.EntityManagerFactory;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import tms.infrastructure.persistence.listener.AuditContext;
import tms.infrastructure.repository.ClientRepository;

/**
 * Punctul de intrare și configurarea aplicației TMS (Spring Boot).
 *
 * <ul>
 *   <li>{@code @SpringBootApplication} = {@code @SpringBootConfiguration} + {@code @EnableAutoConfiguration} +
 *       {@code @ComponentScan}: serviciile, fabricile și repository-urile din {@code tms.*} sunt găsite automat.</li>
 *   <li>Conexiunea la baza de date PostgreSQL este descrisă în {@code META-INF/persistence.xml} (unitatea
 *       {@code tmsPU}); Spring Boot nu citește singur acest fișier, de aceea unitatea este indicată explicit
 *       prin {@link LocalEntityManagerFactoryBean}. Din acest motiv {@code DataSourceAutoConfiguration} este exclusă.</li>
 *   <li>Testele folosesc aceeași clasă prin {@code @SpringBootTest}, dar altă unitate ({@code tmsTestPU}, H2),
 *       aleasă prin proprietatea {@code tms.persistence.unit} din {@code src/test/resources}.</li>
 * </ul>
 */
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@EnableJpaRepositories(basePackages = "tms.infrastructure.repository")
public class TMSApp {

    private static final Logger LOG = LoggerFactory.getLogger(TMSApp.class);

    public static void main(String[] args) {
        SpringApplication.run(TMSApp.class, args);
    }

    /** Ceasul aplicației; listenerii JPA (neinstanțiați de Spring) îl folosesc prin {@link AuditContext}. */
    @Bean
    public Clock clock() {
        Clock ceas = Clock.systemDefaultZone();
        AuditContext.seteazaCeas(ceas);
        return ceas;
    }

    /** EntityManagerFactory construit din unitatea de persistență din {@code META-INF/persistence.xml}. */
    @Bean
    public LocalEntityManagerFactoryBean entityManagerFactory(@Value("${tms.persistence.unit:tmsPU}") String unitate) {
        LocalEntityManagerFactoryBean emf = new LocalEntityManagerFactoryBean();
        emf.setPersistenceUnitName(unitate);
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());   // traduce erorile Hibernate în excepții Spring (DataIntegrityViolationException)
        return emf;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    /** La pornire confirmă conexiunea la baza de date (interogare simplă de numărare). */
    @Bean
    public CommandLineRunner verificaConexiunea(ClientRepository clienti) {
        return args -> LOG.info("TMS pornit. Conexiune la baza de date OK; clienți în baza de date: {}", clienti.count());
    }
}
