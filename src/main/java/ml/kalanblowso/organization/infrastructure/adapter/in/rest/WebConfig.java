package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.domain.vo.Id;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.UUID;

/**
 * Configuration Web MVC.
 * Enregistre le convertisseur permettant de lier un identifiant UUID (chemin d'URL ou paramètre)
 * à la valeur objet domaine {@link Id}.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new Converter<String, Id>() {
            @Override
            public Id convert(String source) {
                if (source == null || source.isBlank()) {
                    return null;
                }
                return new Id(UUID.fromString(source));
            }
        });
    }
}
