package com.lumiere.restaurant.config;

<<<<<<< HEAD
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.Locale;

/**
 * MVC configuration: static resource handlers, simple view controllers,
 * locale resolution (cookie-based) and locale-change interceptor (?lang=tr / ?lang=en).
=======
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MVC configuration: static resource handlers and simple view controllers.
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // ── Static resources ────────────────────────────────────

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Root redirect to login
        registry.addRedirectViewController("/", "/login");
    }
<<<<<<< HEAD

    // ── i18n: Cookie-based locale resolver ──────────────────

    /**
     * Stores the selected locale in a browser cookie ("lang") for 1 year.
     * Default locale is English.
     */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(Locale.ENGLISH);
        resolver.setCookieMaxAge(365 * 24 * 3600);
        resolver.setCookieHttpOnly(false);
        return resolver;
    }

    /**
     * Watches for ?lang=XX query parameter and switches the locale accordingly.
     * Works on any URL — e.g. /admin/tables?lang=tr
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
=======
>>>>>>> 9804a04 (Feature: Payment panel with German-style partial payments and session-based order scope)
}
