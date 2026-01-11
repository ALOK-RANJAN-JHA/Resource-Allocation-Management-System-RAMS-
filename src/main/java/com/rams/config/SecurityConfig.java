package com.rams.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

import javax.sql.DataSource;

@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final DataSource dataSource;
    private final Environment env;
    private final com.rams.usermanagement.service.UserService userService;

    @Bean
    public PersistentTokenRepository persistentTokenRepository() {
        var repo = new org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl();
        repo.setDataSource(dataSource);
        return repo;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           PersistentTokenRepository persistentTokenRepository) throws Exception {

        String rememberKey = env.getProperty("security.rememberme.key", "this_key_will_be_change_for_production");

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // static & public
                .requestMatchers("/css/**", "/js/**", "/images/**", "/icons/**", "/login").permitAll()

                // admin-only dashboard routes (enforced at HTTP layer)
                .requestMatchers("/dashboard/user-list", "/dashboard/pending-request", "/dashboard/resources-occupied").hasRole("ADMIN")

                // allow both roles for these routes
                .requestMatchers("/dashboard","/dashboard/resources", "/dashboard/mybooking", "/dashboard/book-resources", "/dashboard/resources-list").hasAnyRole("ADMIN","USER")

                // any other requests require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/perform_login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll()
            )
            .rememberMe(rm -> rm
                .key(rememberKey)
                .tokenRepository(persistentTokenRepository)
                .rememberMeParameter("remember-me")
                .tokenValiditySeconds(14 * 24 * 60 * 60)
                .userDetailsService(userService)
            )
            .logout(logout -> logout
                .logoutUrl("/perform_logout")
                .deleteCookies("JSESSIONID", "remember-me")
                .logoutSuccessUrl("/login?logout")
            )
            .userDetailsService(userService);

        return http.build();
    }
}
