package com.roamly.booking.config;

import com.roamly.booking.entities.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

/** REST exposure rules adapted from WGU Course Materials (2023). */
@Configuration
public class RestDataConfig implements RepositoryRestConfigurer {

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        config.exposeIdsFor(Country.class, Customer.class, Division.class, Excursion.class, Vacation.class);
        config.setDefaultPageSize(Integer.MAX_VALUE);
        config.setMaxPageSize(Integer.MAX_VALUE);
        // Catalog prices and orders cannot be edited through repository endpoints.
        HttpMethod[] writes = {HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE};
        for (Class<?> type : new Class<?>[]{Vacation.class, Excursion.class, Cart.class, CartItem.class}) {
            config.getExposureConfiguration().forDomainType(type)
                    .withCollectionExposure((metadata, methods) -> methods.disable(writes))
                    .withItemExposure((metadata, methods) -> methods.disable(writes))
                    .withAssociationExposure((metadata, methods) -> methods.disable(writes));
        }
    }
}
