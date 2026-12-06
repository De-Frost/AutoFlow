package com.autoflow;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.validation.Validator;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;

@Configuration
public class ProjectConfig implements WebMvcConfigurer {

    //Paginas que no necesitan un controlador propio
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("index");
        registry.addViewController("/servicios").setViewName("servicios");
        registry.addViewController("/login").setViewName("login");
        registry.addViewController("/acceso_denegado").setViewName("acceso_denegado");
    }

    //El idioma elegido (español por defecto)
    @Bean
    public LocaleResolver localeResolver() {
        var slr = new SessionLocaleResolver();
        slr.setDefaultLocale(Locale.of("es"));
        slr.setLocaleAttributeName("session.current.locale");
        slr.setTimeZoneAttributeName("session.current.timezone");
        return slr;
    }

    //Permite cambiar el idioma
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        var lci = new LocaleChangeInterceptor();
        lci.setParamName("lang");
        return lci;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(localeChangeInterceptor());
    }

    //Los textos de la app se leen de los archivos messages*.properties
    @Bean("messageSource")
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    //Los mensajes de validacion tambien salen de messages*.properties
    @Override
    public Validator getValidator() {
        var validador = new LocalValidatorFactoryBean();
        validador.setValidationMessageSource(messageSource());
        return validador;
    }

    //Cifra la contrasena con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //Direcciones sin sesion: inicio de sesion, errores y archivos estaticos
    public static final String[] PUBLIC_URLS = {
        "/login", "/recuperar/**", "/acceso_denegado", "/error", "/css/**", "/js/**", "/img/**", "/webjars/**"
    };

    //Solo el administrador: usuarios, repuestos, espacios y asignacion de mecanicos
    public static final String[] ADMIN_URLS = {
        "/usuario/**", "/repuesto/**",
        "/espacio/listado", "/espacio/nuevo", "/espacio/editar/**", "/espacio/guardar", "/espacio/*/estado",
        "/orden/*/mecanicos", "/orden/*/asignar", "/orden/*/confirmacion"
    };

    //Solo el cliente: reserva en linea y su confirmacion (HU-R07)
    public static final String[] CLIENTE_URLS = {
        "/reserva/solicitar", "/reserva/confirmada/**"
    };

    //Atencion al cliente: clientes, reservas, recepcion, facturas, disponibilidad y creacion de ordenes
    public static final String[] ADMIN_RECEPCION_URLS = {
        "/cliente/**", "/reserva/**", "/recepcion/**", "/factura/**", "/espacio/disponibilidad",
        "/orden/nueva", "/orden/generar/**", "/orden/*/servicios",
        "/vehiculo/propietario", "/vehiculo/agregar/**", "/vehiculo/guardar"
    };

    //Trabajo del taller: diagnosticos, consumo de repuestos, mecanicos y ordenes
    public static final String[] TALLER_URLS = {
        "/diagnostico/**", "/movimiento/**", "/mecanico/**", "/orden/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(request -> request
                .requestMatchers(PUBLIC_URLS).permitAll()
                .requestMatchers(ADMIN_URLS).hasRole("ADMINISTRADOR")
                .requestMatchers(CLIENTE_URLS).hasRole("CLIENTE")
                .requestMatchers(ADMIN_RECEPCION_URLS).hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA")
                .requestMatchers(TALLER_URLS).hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA", "MECANICO")
                .anyRequest().authenticated()
        ).formLogin(form -> form //Formulario de inicio de sesion
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout //Cierre de sesion
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions //Usuario sin permiso
                .accessDeniedPage("/acceso_denegado")
        );
        return http.build();
    }
}
