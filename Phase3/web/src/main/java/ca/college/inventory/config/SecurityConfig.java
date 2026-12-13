package ca.college.inventory.config;
import ca.college.inventory.model.Role;
import ca.college.inventory.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService userDetailsService(UserRepository repo){return name->repo.findByUsername(name.toLowerCase(java.util.Locale.ROOT)).orElseThrow(()->new UsernameNotFoundException("User not found"));}
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a->a
   .requestMatchers("/","/about","/guide","/register","/login","/css/**","/error").permitAll()
   .requestMatchers("/admin","/admin/**").hasRole("ADMIN")
   .requestMatchers(HttpMethod.GET,"/restock").authenticated()
   .requestMatchers(HttpMethod.POST,"/restock/sync").hasRole("ADMIN")
   .requestMatchers("/products/new").hasAnyRole("ADMIN","STAFF")
   .requestMatchers(HttpMethod.POST,"/products").hasAnyRole("ADMIN","STAFF")
   .requestMatchers(HttpMethod.GET,"/products","/products/**").hasAnyRole("ADMIN","STAFF","VIEWER")
   .anyRequest().denyAll())
   .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/products",true).permitAll())
   .logout(l->l.logoutSuccessUrl("/login?logout").permitAll()).build();
 }
 @Bean CommandLineRunner demoUsers(UserRepository repo,PasswordEncoder encoder){return args->{
  for(Role role:Role.values()){
   String name=role.name().toLowerCase(java.util.Locale.ROOT);
   if(!repo.existsByUsername(name)) repo.save(new ca.college.inventory.model.User(name,encoder.encode(System.getenv().getOrDefault("STOCKIT_"+role.name()+"_PASSWORD",name+"12345!")),role));
  }
 };}
}
