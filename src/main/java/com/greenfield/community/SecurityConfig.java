package com.greenfield.community;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
  http.authorizeHttpRequests(auth -> auth
   .requestMatchers("/","/resident-signup","/login","/css/**","/js/**","/style.css","/visitor/verify/**").permitAll()
   .requestMatchers("/admin/**").hasAnyRole("ADMIN","SUPER_ADMIN")
   .requestMatchers("/security/**").hasAnyRole("SECURITY_GUARD","ADMIN","SUPER_ADMIN")
   .requestMatchers("/maintenance/**").hasAnyRole("MAINTENANCE_STAFF","ADMIN","SUPER_ADMIN")
   .requestMatchers("/resident/**").hasRole("RESIDENT")
   .anyRequest().authenticated())
  .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login").defaultSuccessUrl("/dashboard",true).failureUrl("/login?error=true").permitAll())
  .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/").invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
  .sessionManagement(s -> s.maximumSessions(1).maxSessionsPreventsLogin(false));
  return http.build();
 }
}