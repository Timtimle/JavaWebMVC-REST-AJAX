package vn.edu.hcmute.restajax.service;

import java.util.List;
import vn.edu.hcmute.restajax.dto.CategoryDto;
import vn.edu.hcmute.restajax.dto.CategoryInput;
import vn.edu.hcmute.restajax.dto.ProductDto;
import vn.edu.hcmute.restajax.dto.ProductInput;
import vn.edu.hcmute.restajax.entity.Category;
import vn.edu.hcmute.restajax.entity.Product;
import vn.edu.hcmute.restajax.mapper.CategoryMapper;
import vn.edu.hcmute.restajax.mapper.ProductMapper;
import vn.edu.hcmute.restajax.repository.CategoryRepository;
import vn.edu.hcmute.restajax.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CatalogService {
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final FileStorageService storage;

    public CatalogService(CategoryRepository categories, ProductRepository products,
                          CategoryMapper categoryMapper, ProductMapper productMapper,
                          FileStorageService storage) {
        this.categories = categories;
        this.products = products;
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.storage = storage;
    }

    private Pageable pageOf(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)), sort);
    }

    @Transactional(readOnly = true)
    public Page<CategoryDto> categories(String keyword, int page, int size) {
        Pageable pageable = pageOf(page, size, Sort.by("id").ascending());
        String term = keyword == null ? "" : keyword.trim();
        return categories.findByNameContainingIgnoreCase(term, pageable).map(categoryMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> allCategories() {
        return categories.findAll(Sort.by("name").ascending()).stream().map(categoryMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto category(long id) {
        return categoryMapper.toDto(requireCategory(id));
    }

    private Category requireCategory(long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceMissingException("Category not found: " + id));
    }

    private Product requireProduct(long id) {
        return products.findById(id)
                .orElseThrow(() -> new ResourceMissingException("Product not found: " + id));
    }

    @Transactional
    public CategoryDto createCategory(CategoryInput input) {
        checkUniqueCategory(input.getName(), null);
        Category category = new Category();
        categoryMapper.copy(input, category);
        return categoryMapper.toDto(categories.save(category));
    }

    @Transactional
    public CategoryDto updateCategory(long id, CategoryInput input) {
        Category category = requireCategory(id);
        checkUniqueCategory(input.getName(), id);
        categoryMapper.copy(input, category);
        return categoryMapper.toDto(categories.save(category));
    }

    private void checkUniqueCategory(String name, Long currentId) {
        String clean = name.trim();
        boolean exists = currentId == null
                ? categories.existsByNameIgnoreCase(clean)
                : categories.existsByNameIgnoreCaseAndIdNot(clean, currentId);
        if (exists) {
            throw new CatalogConflictException("Category name already exists");
        }
    }

    @Transactional
    public CategoryDto uploadCategoryIcon(long id, MultipartFile file) {
        Category category = requireCategory(id);
        category.setIcon(storage.saveImage(file, "categories"));
        return categoryMapper.toDto(categories.save(category));
    }

    @Transactional
    public void deleteCategory(long id) {
        requireCategory(id);
        if (products.existsByCategoryId(id)) {
            throw new CatalogConflictException("Move or delete products in this category first");
        }
        categories.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> products(String keyword, Long categoryId, int page, int size,
                                     boolean sortPriceAscending) {
        Sort sort = sortPriceAscending ? Sort.by("price").ascending().and(Sort.by("id"))
                : Sort.by("id").descending();
        Pageable pageable = pageOf(page, size, sort);
        String term = keyword == null ? "" : keyword.trim();
        Page<Product> result;
        if (categoryId == null) {
            result = products.findByNameContainingIgnoreCase(term, pageable);
        } else {
            result = products.findByCategoryIdAndNameContainingIgnoreCase(categoryId, term, pageable);
        }
        return result.map(productMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ProductDto product(long id) {
        return productMapper.toDto(requireProduct(id));
    }

    @Transactional
    public ProductDto createProduct(ProductInput input) {
        Product product = new Product();
        productMapper.copy(input, product);
        product.setCategory(requireCategory(input.getCategoryId()));
        return productMapper.toDto(products.save(product));
    }

    @Transactional
    public ProductDto updateProduct(long id, ProductInput input) {
        Product product = requireProduct(id);
        productMapper.copy(input, product);
        product.setCategory(requireCategory(input.getCategoryId()));
        return productMapper.toDto(products.save(product));
    }

    @Transactional
    public ProductDto uploadProductImage(long id, MultipartFile file) {
        Product product = requireProduct(id);
        product.setImage(storage.saveImage(file, "products"));
        return productMapper.toDto(products.save(product));
    }

    @Transactional
    public void deleteProduct(long id) {
        requireProduct(id);
        products.deleteById(id);
    }
}
