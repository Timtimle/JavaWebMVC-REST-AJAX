package vn.edu.hcmute.restajax.dto;

import java.math.BigDecimal;

public class ProductDto {
    private Long id;
    private String name;
    private BigDecimal price;
    private Integer quantity;
    private String description;
    private Long categoryId;
    private String categoryName;
    private String image;

    public ProductDto(Long id, String name, BigDecimal price, Integer quantity,
                      String description, Long categoryId, String categoryName, String image) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.image = image;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public Integer getQuantity() { return quantity; }
    public String getDescription() { return description; }
    public Long getCategoryId() { return categoryId; }
    public String getImage() { return image; }
    public String getCategoryName() { return categoryName; }
}
