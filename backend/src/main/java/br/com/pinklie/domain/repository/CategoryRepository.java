package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.CatalogFilterOptions;

public interface CategoryRepository {

    CatalogFilterOptions loadFilterOptions();
}
