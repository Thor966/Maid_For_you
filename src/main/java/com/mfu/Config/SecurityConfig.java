package com.mfu.Config;

import java.security.SecureRandom;
import java.util.Base64;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private DataSource dataSource;

    @Value("${Remember_Me_Key}")
    private String RememberMeKey;
    

    @Bean
    PersistentTokenRepository persistentTokenRepo() {
        logger.info("Initializing PersistentTokenRepository for Remember-Me feature...");
        JdbcTokenRepositoryImpl tokenImpl = new JdbcTokenRepositoryImpl();
        tokenImpl.setDataSource(dataSource);
        logger.debug("DataSource set in JdbcTokenRepositoryImpl.");
        return tokenImpl;
    }

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {

        logger.info("Configuring SecurityFilterChain...");

        http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> {
                logger.debug("Session fixation protection disabled (mobile/desktop switching support).");
                session.sessionFixation().none();
            });
        

        logger.debug("Configuring public URL access and authentication rules...");

        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(requests -> requests
                .requestMatchers("/","/about",
                		"/service","/bookings",
                		"/contact","/signup",
                		"/login","/user_register",
                		"/contactus","/forgot",
                		"/verify_otp","/updatePass",
                		"/verify-otp","/send-otp",
                		"/update_password","/filter_area",
                		"/subscribe","/filter_service",
                		"/maid_filter","/css/**", 
                		"/js/**","/images/**", 
                		"/webjars/**","/favicon.ico", 
                		"/*.png","/*.jpg", "/*.jpeg", 
                        "/*.gif", "/*.svg").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> {
                logger.info("Configuring formLogin with custom login page...");
                form.loginPage("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/postLogin", true)
                .failureUrl("/login?error=true")
                .permitAll();
            })

            .logout(logout -> {
                logger.info("Logout configured with URL: /logout");
                logout.logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .permitAll();
            })

            .rememberMe(remember -> {
                logger.info("Configuring Remember-Me feature (7 days)...");
                remember
                    .key(RememberMeKey)
                    .tokenRepository(persistentTokenRepo())
                    .tokenValiditySeconds(7 * 24 * 60 * 60)
                    .userDetailsService(customUserDetailsService)
                    .rememberMeParameter("remember-me")
                    .rememberMeCookieName("remember-me-cookie")
                    .useSecureCookie(false); // Required for localhost
                logger.debug("Remember-Me cookie name: remember-me-cookie");
            });

        logger.info("SecurityFilterChain created successfully.");

        return http.build();
    }

    @SuppressWarnings("removal")
    @Bean
    AuthenticationManager authManager(HttpSecurity http) throws Exception {
        logger.info("Building AuthenticationManager with CustomUserDetailsService...");
        AuthenticationManager authManager =
                http.getSharedObject(AuthenticationManagerBuilder.class)
                        .userDetailsService(customUserDetailsService)
                        .passwordEncoder(encoder())
                        .and()
                        .build();

        logger.debug("AuthenticationManager initialized.");
        return authManager;
    }

    @Bean
    BCryptPasswordEncoder encoder() {
        logger.info("BCryptPasswordEncoder bean created.");
        return new BCryptPasswordEncoder();
    }
}
