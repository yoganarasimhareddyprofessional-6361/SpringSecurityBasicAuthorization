package com.yog.test.springjpa.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class EMSUpdatedSecurityConfig {

    //Step 1: Add @EnableWebSecurity to enable Spring Security
    //Step 2: Add @Configuration to enable Spring Security Configuration
    //Step 3: Add user details service bean
    //Step 4: Add password encoder bean
    //Step 5: use bean of passwords encoder in userDetailsService method for password encoding
    //Step 6: create a securityFilterChain of http security and use it in configure method for security configuration
    //VERIFY --> /inventory/home wont have security exceptthis all child endpoints of  /inventory will have security

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails STAFF = User.withUsername("yog").password(passwordEncoder.encode("Meow@1")).roles("STAFF").build();
        UserDetails PRODUCT_OWNER = User.withUsername("Dis").password(passwordEncoder.encode("Meow@2")).roles("PRODUCT_MANAGER").build();
        UserDetails CONSUMER = User.withUsername("Dur").password(passwordEncoder.encode("Meow@3")).roles("CONSUMER").build();
        return new InMemoryUserDetailsManager(STAFF, PRODUCT_OWNER, CONSUMER);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                // 1. Use authorizeHttpRequests() instead of authorizeRequests()
                .authorizeHttpRequests(authorize -> authorize
                        // 2. Use requestMatchers() instead of antMatchers()
                        // Combine all authorization rules into a single block
                        .requestMatchers("/inventory/home").permitAll()
                        .requestMatchers("/inventory/**").authenticated() //except /home all are secured
                        .anyRequest().denyAll() // Good practice: deny anything not explicitly permitted or authenticated
                )
                // 3. Use Lambda DSL or withDefaults() for httpBasic
                .httpBasic(withDefaults()) // or .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
