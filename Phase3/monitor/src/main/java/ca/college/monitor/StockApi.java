package ca.college.monitor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api")
@Transactional
public class StockApi {
    private final StockRepository stocks;

    public StockApi(StockRepository stocks) { this.stocks = stocks; }

    @GetMapping("/stocks")
    public List<Stock> all() { return stocks.findAll(); }

    @GetMapping("/stocks/{sku}")
    public Stock find(@PathVariable String sku) {
        return stocks.findById(sku).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    @PostMapping("/stocks")
    @ResponseStatus(CREATED)
    public Stock create(@Valid @RequestBody Stock item) {
        if (stocks.existsById(item.sku)) throw new ResponseStatusException(CONFLICT);
        return stocks.save(item);
    }

    @PutMapping("/stocks/{sku}")
    public Stock edit(@PathVariable String sku, @Valid @RequestBody Stock item) {
        if (!sku.equals(item.sku)) throw new ResponseStatusException(BAD_REQUEST);
        find(sku);
        return stocks.save(item);
    }

    @DeleteMapping("/stocks/{sku}")
    @ResponseStatus(NO_CONTENT)
    public void delete(@PathVariable String sku) { stocks.delete(find(sku)); }

    public record Snapshot(@NotNull List<@NotNull @Valid Stock> items) {}

    // One transaction replaces the mirror, including removals and SKU changes during outages.
    @PutMapping("/snapshot")
    @ResponseStatus(NO_CONTENT)
    public void replace(@Valid @RequestBody Snapshot snapshot) {
        var items = snapshot.items();
        if (items.stream().map(s -> s.sku).distinct().count() != items.size())
            throw new ResponseStatusException(CONFLICT);
        stocks.deleteAllInBatch();
        stocks.saveAll(items);
    }

    public record Alert(String sku, String name, int quantity, int reorderLevel, int orderUnits) {}
    public record Report(int tracked, long units, List<Alert> alerts) {}

    @GetMapping("/restock")
    public Report report() {
        var items = stocks.findAll();
        var alerts = items.stream().filter(s -> s.suggestedOrder() > 0)
            .map(s -> new Alert(s.sku, s.name, s.quantity, s.reorderLevel, s.suggestedOrder()))
            .sorted(Comparator.comparingInt(Alert::orderUnits).reversed().thenComparing(Alert::sku))
            .toList();
        return new Report(items.size(), alerts.stream().mapToLong(Alert::orderUnits).sum(), alerts);
    }
}
