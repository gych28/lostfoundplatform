package com.whut.lostfound.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger 文档配置。
 * 访问地址：/swagger-ui.html ，OpenAPI JSON：/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "BearerAuth";

    @Bean
    public OpenAPI lostFoundOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("校园失物招领平台 API")
                        .description("武汉理工大学毕业设计 —— 校园失物招领平台后端接口文档。"
                                + "包含用户、失物、招领、认领归还闭环与智能匹配等模块。")
                        .version("v1.0.0")
                        .contact(new Contact().name("gych28").url("https://github.com/gych28"))
                        .license(new License().name("MIT")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录后获取的 JWT，填入时无需加 Bearer 前缀")));
    }
}
