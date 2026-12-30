package com.sanchez.microservicios_usuarios.app.usuarios.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.ReactivePageableHandlerMethodArgumentResolver;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.result.method.annotation.ArgumentResolverConfigurer;

@Configuration
public class WebConfig implements WebFluxConfigurer {
    public void configureArgumentResolvers(ArgumentResolverConfigurer configurer) {
        var resolver = new ReactivePageableHandlerMethodArgumentResolver();
        resolver.setMaxPageSize(100);
        configurer.addCustomResolver(resolver);
    }
}
