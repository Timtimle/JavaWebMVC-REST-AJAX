package vn.edu.hcmute.restajax.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI courseApi() {
        return new OpenAPI().info(new Info()
                .title("Category & Product REST API")
                .version("1.0.0")
                .description("WEBPR330479 | 24110008 - Nguyen Gia Bao | Swagger 3"));
    }
}
