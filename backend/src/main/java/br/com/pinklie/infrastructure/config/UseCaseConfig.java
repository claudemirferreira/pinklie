package br.com.pinklie.infrastructure.config;

import br.com.pinklie.application.usecase.GetProductDetailUseCase;
import br.com.pinklie.application.usecase.ListActiveProductsUseCase;
import br.com.pinklie.application.usecase.ListCatalogFiltersUseCase;
import br.com.pinklie.application.usecase.SearchCatalogUseCase;
import br.com.pinklie.domain.repository.CategoryRepository;
import br.com.pinklie.domain.repository.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    SearchCatalogUseCase searchCatalogUseCase(ProductRepository productRepository) {
        return new SearchCatalogUseCase(productRepository);
    }

    @Bean
    ListActiveProductsUseCase listActiveProductsUseCase(SearchCatalogUseCase searchCatalogUseCase) {
        return new ListActiveProductsUseCase(searchCatalogUseCase);
    }

    @Bean
    GetProductDetailUseCase getProductDetailUseCase(ProductRepository productRepository) {
        return new GetProductDetailUseCase(productRepository);
    }

    @Bean
    ListCatalogFiltersUseCase listCatalogFiltersUseCase(CategoryRepository categoryRepository) {
        return new ListCatalogFiltersUseCase(categoryRepository);
    }
}
