package ca.college.inventory.controller;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ca.college.inventory.model.*;
import ca.college.inventory.repository.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
@Controller @RequestMapping("/admin")
public class AdminController {
 private final ProductRepository products; private final UserRepository users;
 private final RestockController monitor;
 public AdminController(RestockController monitor,ProductRepository products,UserRepository users){this.monitor=monitor;this.products=products;this.users=users;}
 @InitBinder("product") void bind(org.springframework.web.bind.WebDataBinder binder){binder.setAllowedFields("name","sku","category","quantity","price","reorderLevel","supplier");}
 @ModelAttribute("categories") Category[] categories(){return Category.values();}
 @GetMapping String dashboard(Model model){model.addAttribute("products",products.findAll(Sort.by("name")));model.addAttribute("userCount",users.count());return "admin/index";}
 private Product find(Long id){return products.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @GetMapping("/products/{id}/edit") String edit(@PathVariable Long id,Model model){model.addAttribute("product",find(id));model.addAttribute("productId",id);return "admin/edit";}
 @PostMapping("/products/{id}/edit") String update(@PathVariable Long id,@Valid @ModelAttribute("product") Product form,BindingResult errors,Model model,RedirectAttributes flash){
  Product existing=find(id); model.addAttribute("productId",id);
  if(form.getSku()!=null && !form.getSku().equalsIgnoreCase(existing.getSku()) && products.existsBySkuIgnoreCase(form.getSku()))errors.rejectValue("sku","duplicate","This SKU is already registered");
  if(errors.hasErrors())return "admin/edit";
  existing.setName(form.getName());existing.setSku(form.getSku());existing.setCategory(form.getCategory());existing.setQuantity(form.getQuantity());existing.setPrice(form.getPrice());existing.setReorderLevel(form.getReorderLevel());existing.setSupplier(form.getSupplier());
  try{products.saveAndFlush(existing);}catch(DataIntegrityViolationException e){errors.rejectValue("sku","duplicate","SKU already exists");return "admin/edit";}
  monitor.afterChange(flash);return "redirect:/admin";
 }
 @PostMapping("/products/{id}/delete") String delete(@PathVariable Long id,RedirectAttributes flash){products.delete(find(id));monitor.afterChange(flash);return "redirect:/admin";}
}
