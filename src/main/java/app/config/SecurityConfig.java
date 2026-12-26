package app.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
 @Bean UserDetailsService users(PasswordEncoder encoder, @Value("${tracker.username}") String username, @Value("${tracker.password}") String password) {
  if(username.isBlank() || password.isBlank()) throw new IllegalStateException("Set TRACKER_USERNAME and TRACKER_PASSWORD");
  return new InMemoryUserDetailsManager(User.withUsername(username).password(encoder.encode(password)).roles("USER").build());
 }
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a -> a.requestMatchers("/login","/css/**","/theme.js").permitAll().anyRequest().authenticated())
   .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/",true).permitAll())
   .logout(l -> l.logoutSuccessUrl("/login?logout")).build();
 }
}
