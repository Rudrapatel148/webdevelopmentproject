package ca.college.inventory;
import ca.college.inventory.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"monitor.url=http://127.0.0.1:1/api","spring.datasource.url=jdbc:h2:mem:stockit_test;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class SecurityIntegrationTest {
 @Autowired MockMvc mvc; @Autowired UserRepository users; @Autowired PasswordEncoder encoder;
 @Test void publicHome() throws Exception {mvc.perform(get("/")).andExpect(status().isOk());}
 @Test void anonymousRedirect() throws Exception {mvc.perform(get("/products")).andExpect(status().is3xxRedirection());}
 @Test void viewerDenied() throws Exception {mvc.perform(get("/admin").with(user("viewer").roles("VIEWER"))).andExpect(status().isForbidden());mvc.perform(get("/products/new").with(user("viewer").roles("VIEWER"))).andExpect(status().isForbidden());}
 @Test void staffAllowed() throws Exception {mvc.perform(get("/products/new").with(user("staff").roles("STAFF"))).andExpect(status().isOk());}
 @Test void adminAllowed() throws Exception {mvc.perform(get("/admin").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());}
 @Test void csrfRequired() throws Exception {mvc.perform(post("/admin/products/1/delete").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());}
 @Test void registrationHashesPassword() throws Exception {mvc.perform(post("/register").with(csrf()).param("username","testviewer").param("password","Example123!")).andExpect(redirectedUrl("/login?registered"));var u=users.findByUsername("testviewer").orElseThrow();assertTrue(encoder.matches("Example123!",u.getPassword()));assertEquals("VIEWER",u.getRole().name());}
 @Test void offline() throws Exception {
  mvc.perform(get("/restock").with(user("viewer").roles("VIEWER")))
    .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Stock monitor unavailable")));
  mvc.perform(post("/restock/sync").with(csrf()).with(user("staff").roles("STAFF"))).andExpect(status().isForbidden());
 }
 @Test void search() throws Exception {
  mvc.perform(get("/products").param("term","el-1002").with(user("viewer").roles("VIEWER")))
   .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("USB-C Hub")))
   .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Wireless Mouse"))));
 }
 @Test void lowercaseSkuIsNormalized() {
  var p = new ca.college.inventory.model.Product();
  p.setSku("zz-111");
  assertEquals("ZZ-111",p.getSku());
 }
}
