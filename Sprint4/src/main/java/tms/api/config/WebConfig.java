package tms.api.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.support.OpenEntityManagerInViewInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configurarea stratului web. {@code TMSApp} exclude {@code DataSourceAutoConfiguration} (conexiunea vine din
 * {@code persistence.xml}), deci Spring Boot nu activează singur „Open EntityManager In View". Fără el,
 * colecțiile {@code LAZY} (liniile comenzii, alocările rutei) ar fi neinițializate în momentul în care Jackson
 * serializează răspunsul, adică după încheierea tranzacției serviciului. Interceptorul de mai jos ține
 * {@code EntityManager}-ul deschis pe durata unei cereri HTTP.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final EntityManagerFactory emf;

    public WebConfig(EntityManagerFactory emf) { this.emf = emf; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        OpenEntityManagerInViewInterceptor oemiv = new OpenEntityManagerInViewInterceptor();
        oemiv.setEntityManagerFactory(emf);
        registry.addWebRequestInterceptor(oemiv);
    }
}
