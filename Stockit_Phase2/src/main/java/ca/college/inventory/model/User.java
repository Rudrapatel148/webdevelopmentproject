package ca.college.inventory.model;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.*;
@Entity @Table(name="app_users")
public class User implements UserDetails {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=40) private String username;
 @Column(nullable=false,length=100) private String password;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
 protected User() {}
 public User(String username,String password,Role role){this.username=username;this.password=password;this.role=role;}
 public Long getId(){return id;}
 public String getUsername(){return username;}
 public String getPassword(){return password;}
 public Role getRole(){return role;}
 public Collection<? extends GrantedAuthority> getAuthorities(){return List.of(new SimpleGrantedAuthority("ROLE_"+role.name()));}
 public boolean isAccountNonExpired(){return true;}
 public boolean isAccountNonLocked(){return true;}
 public boolean isCredentialsNonExpired(){return true;}
 public boolean isEnabled(){return true;}
}
