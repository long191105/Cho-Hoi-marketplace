package com.example.testfixture;

import com.example.demo.controller.ApiExceptionHandler;
import com.example.demo.controller.ListingController;
import com.example.demo.security.JwtAuthenticationFilter;
import com.example.demo.security.JwtService;
import com.example.demo.security.SecurityConfig;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootConfiguration
@EnableAutoConfiguration(excludeName = {
        "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
        "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration"
})
@Import({
        ListingController.class,
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtService.class,
        ApiExceptionHandler.class,
        ApiExceptionHandlerTestApplication.RequiredParameterFixtureController.class
})
public class ApiExceptionHandlerTestApplication {

    @RestController
    static class RequiredParameterFixtureController {

        @GetMapping("/api/test/required-param")
        String requiredParameter(@RequestParam("value") String value) {
            return value;
        }
    }
}
