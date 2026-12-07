package vn.edu.hcmute.restajax.mapper;

import vn.edu.hcmute.restajax.dto.ProductDto;
import vn.edu.hcmute.restajax.dto.ProductInput;
import vn.edu.hcmute.restajax.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductDto toDto(Product entity) {
        return new ProductDto(entity.getId(), entity.getName(), entity.getPrice(),
                entity.getQuantity(), entity.getDescription(), entity.getCategory().getId(),
                entity.getCategory().getName(), entity.getImage());
    }

    public void copy(ProductInput input, Product target) {
        target.setName(input.getName().trim());
        target.setPrice(input.getPrice());
        target.setQuantity(input.getQuantity());
        target.setDescription(input.getDescription() == null ? "" : input.getDescription().trim());
    }
}
