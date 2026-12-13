package ca.college.inventory.controller;
import ca.college.inventory.model.*;
import ca.college.inventory.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;
@Controller
public class AuthController {
 private final UserRepository repo; private final PasswordEncoder encoder;
 public AuthController(UserRepository repo,PasswordEncoder encoder){this.repo=repo;this.encoder=encoder;}
 @GetMapping("/login") String login(){return "login";}
 @GetMapping("/register") String form(Model model){model.addAttribute("registration",new RegistrationForm());return "register";}
 @PostMapping("/register") String register(@Valid @ModelAttribute("registration") RegistrationForm form,BindingResult errors){
  String name=form.getUsername()==null?"":form.getUsername().toLowerCase(java.util.Locale.ROOT);
  if(repo.existsByUsername(name))errors.rejectValue("username","duplicate","Username already exists");
  if(form.getPassword()!=null && form.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)errors.rejectValue("password","length","Password must be at most 72 UTF-8 bytes");
  if(errors.hasErrors())return "register";
  try{repo.saveAndFlush(new User(name,encoder.encode(form.getPassword()),Role.VIEWER));}
  catch(DataIntegrityViolationException e){errors.rejectValue("username","duplicate","Username already exists");return "register";}
  return "redirect:/login?registered";
 }
}
