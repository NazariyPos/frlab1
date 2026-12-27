package sumdu.edu.ua.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.Locale;

@Configuration
public class LanguageConfig implements WebMvcConfigurer {

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver r = new CookieLocaleResolver();
        r.setDefaultLocale(new Locale("uk"));
        r.setCookieName("lang");
        r.setCookieMaxAge(60 * 60 * 24 * 30); // 30 днів
        return r;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        var i = new LocaleChangeInterceptor();
        i.setParamName("lang");
        return i;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }

    @Bean
    public ResourceBundleMessageSource messageSource() {
        ResourceBundleMessageSource s = new ResourceBundleMessageSource();
        s.setBasenames("messages");
        s.setDefaultEncoding("UTF-8");
        // без перекладу для мови — messages.properties (uk), а не локаль ОС контейнера
        s.setFallbackToSystemLocale(false);
        return s;
    }
}