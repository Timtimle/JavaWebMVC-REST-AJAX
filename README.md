# REST API + AJAX

Spring Boot 3, Java 25 (LTS), Spring Data JPA, Thymeleaf, H2 and Swagger 3.

## Features

- REST CRUD for Category and Product.
- Search, pagination and input validation.
- Upload category icons and product images.
- AJAX interface using Fetch API.

## Run

```bash
mvn clean package
java -jar target/rest-ajax-1.0.0.jar
```

- Web: http://localhost:8085
- Swagger UI: http://localhost:8085/swagger-ui/index.html
- REST API: `/api/categories`, `/api/products`

H2 data is stored in `data/`; uploaded images are stored in `uploads/`.
