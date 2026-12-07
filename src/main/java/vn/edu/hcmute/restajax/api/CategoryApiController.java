package vn.edu.hcmute.restajax.api;

import jakarta.validation.Valid;
import vn.edu.hcmute.restajax.dto.CategoryDto;
import vn.edu.hcmute.restajax.dto.CategoryInput;
import vn.edu.hcmute.restajax.service.CatalogService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/categories")
public class CategoryApiController {
    private final CatalogService service;

    public CategoryApiController(CatalogService service) {
        this.service = service;
    }

    @GetMapping
    public Page<CategoryDto> list(@RequestParam(defaultValue = "") String q,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "5") int size) {
        return service.categories(q, page, size);
    }

    @GetMapping("/{id}")
    public CategoryDto get(@PathVariable long id) {
        return service.category(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto create(@Valid @RequestBody CategoryInput input) {
        return service.createCategory(input);
    }

    @PutMapping("/{id}")
    public CategoryDto update(@PathVariable long id, @Valid @RequestBody CategoryInput input) {
        return service.updateCategory(id, input);
    }

    @PostMapping(value = "/{id}/icon", consumes = "multipart/form-data")
    public CategoryDto uploadImage(@PathVariable long id, @RequestPart("file") MultipartFile file) {
        return service.uploadCategoryIcon(id, file);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.deleteCategory(id);
    }
}
