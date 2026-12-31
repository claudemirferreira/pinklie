package br.com.pinklie.domain.security;

import br.com.pinklie.domain.model.Customer;

public interface TokenIssuer {

    String issue(Customer customer);
}
