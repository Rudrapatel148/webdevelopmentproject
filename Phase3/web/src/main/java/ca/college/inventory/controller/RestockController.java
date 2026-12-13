package ca.college.inventory.controller;

import ca.college.inventory.repository.ProductRepository;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RestockController {
    private final RestTemplate client;
    private final ProductRepository products;
    private volatile boolean pending = true;

    public RestockController(RestTemplateBuilder builder, ProductRepository products,
                             @Value("${monitor.url}") String url) {
        this.products = products;
        client = builder.rootUri(url).setConnectTimeout(Duration.ofSeconds(1))
            .setReadTimeout(Duration.ofSeconds(3)).build();
    }

    public record Item(String sku, String name, int quantity, int reorderLevel) {}
    public record Alert(String sku, String name, int quantity, int reorderLevel, int orderUnits) {}
    public record Report(int tracked, long units, List<Alert> alerts) {}

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() { sync(); }

    public synchronized boolean sync() {
        var items = products.findAll().stream().map(p -> new Item(p.getSku().toUpperCase(Locale.ROOT), p.getName(),
            p.getQuantity(), p.getReorderLevel())).toList();
        try {
            client.put("/snapshot", Map.of("items", items));
            pending = false;
        } catch (RestClientException ex) {
            pending = true;
        }
        return !pending;
    }

    public void afterChange(RedirectAttributes flash) {
        if (!sync()) flash.addFlashAttribute("warning",
            "Inventory saved. Stock monitor unavailable. Open Restock to retry.");
    }

    @PostMapping("/restock/sync")
    public String refresh() {
        sync();
        return "redirect:/restock";
    }

    @GetMapping("/restock")
    public String dashboard(Model model) {
        try {
            if (!pending || sync()) {
                model.addAttribute("report", client.getForObject("/restock", Report.class));
            }
        } catch (RestClientException ex) {
            pending = true;
        }
        return "restock";
    }
}
