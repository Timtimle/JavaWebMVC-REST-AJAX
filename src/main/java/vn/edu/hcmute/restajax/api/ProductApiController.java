package vn.edu.hcmute.restajax.api;

import jakarta.validation.Valid;
import vn.edu.hcmute.restajax.dto.ProductDto;
import vn.edu.hcmute.restajax.dto.ProductInput;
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
@RequestMapping("/api/products")
public class ProductApiController {
    private final CatalogService service;

    public ProductApiController(CatalogService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ProductDto> list(@RequestParam(defaultValue = "") String q,
                                 @RequestParam(required = false) Long categoryId,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "5") int size,
                                 @RequestParam(defaultValue = "false") boolean priceAsc) {
        return service.products(q, categoryId, page, size, priceAsc);
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable long id) {
        return service.product(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductInput input) {
        return service.createProduct(input);
    }

    @PutMapping("/{id}")
    public ProductDto update(@PathVariable long id, @Valid @RequestBody ProductInput input) {
        return service.updateProduct(id, input);
    }

    @PostMapping(value = "/{id}/image", consumes = "multipart/form-data")
    public ProductDto uploadImage(@PathVariable long id, @RequestPart("file") MultipartFile file) {
        return service.uploadProductImage(id, file);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.deleteProduct(id);
    }
}
