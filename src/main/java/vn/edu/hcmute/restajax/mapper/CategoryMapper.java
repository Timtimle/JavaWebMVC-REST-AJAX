package vn.edu.hcmute.restajax.mapper;

import vn.edu.hcmute.restajax.dto.CategoryDto;
import vn.edu.hcmute.restajax.dto.CategoryInput;
import vn.edu.hcmute.restajax.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public CategoryDto toDto(Category category) {
        return new CategoryDto(category.getId(), category.getName(), category.getDescription(), category.getIcon());
    }

    public void copy(CategoryInput input, Category target) {
        target.setName(input.getName().trim());
        target.setDescription(input.getDescription() == null ? "" : input.getDescription().trim());
    }
}
