package ca.college.inventory.model;
import jakarta.validation.constraints.*;
public class RegistrationForm {
 @NotBlank @Pattern(regexp="[A-Za-z0-9_]{3,40}",message="Use 3–40 letters, numbers or underscores") private String username;
 @NotBlank @Size(min=8,max=64,message="Use 8–64 characters") private String password;
 public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getPassword(){return password;} public void setPassword(String v){password=v;}
}
