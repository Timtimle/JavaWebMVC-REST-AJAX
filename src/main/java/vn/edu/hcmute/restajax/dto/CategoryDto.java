package vn.edu.hcmute.restajax.dto;

public class CategoryDto {
    private Long id;
    private String name;
    private String description;
    private String icon;

    public CategoryDto(Long id, String name, String description, String icon) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public String getDescription() { return description; }
}
