package techkart.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Product description is required")
    @Column(nullable = false, length = 1000)
    private String description;

    @DecimalMin(
            value = "0.01",
            message = "Price must be greater than 0"
    )
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Min(
            value = 0,
            message = "Stock cannot be negative"
    )
    @Column(nullable = false)
    private Integer stock;

    @NotBlank(message = "Category is required")
    private String category;

    private String imageUrl;
}