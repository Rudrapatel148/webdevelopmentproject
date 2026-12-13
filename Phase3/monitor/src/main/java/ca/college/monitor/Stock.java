package ca.college.monitor;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Stock {
    @Id @NotNull @Pattern(regexp="[A-Z0-9-]{3,30}")
    public String sku;
    @NotBlank @Size(max=100)
    public String name;
    @NotNull @Min(0) @Max(100000)
    public Integer quantity;
    @NotNull @Min(0) @Max(100000)
    public Integer reorderLevel;

    public Stock() {}
    Stock(String sku, String name, int quantity, int reorderLevel) {
        this.sku = sku;
        this.name = name;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
    }

    int suggestedOrder() {
        return quantity > reorderLevel ? 0 : Math.max(1, 2 * reorderLevel) - quantity;
    }
}
