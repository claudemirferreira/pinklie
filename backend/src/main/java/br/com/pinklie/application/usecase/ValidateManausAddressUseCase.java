package br.com.pinklie.application.usecase;

import br.com.pinklie.application.exception.DeliveryOnlyManausException;
import br.com.pinklie.application.exception.IncompleteCepException;
import br.com.pinklie.domain.model.ManausCep;

public class ValidateManausAddressUseCase {

    public ManausCep execute(String cep, String city, String state) {
        ManausCep parsed;
        try {
            parsed = ManausCep.parse(cep);
        } catch (IllegalArgumentException exception) {
            if ("CEP incompleto".equals(exception.getMessage())) {
                throw new IncompleteCepException();
            }
            throw new DeliveryOnlyManausException();
        }
        if (!"Manaus".equalsIgnoreCase(trim(city)) || !"AM".equalsIgnoreCase(trim(state))) {
            throw new DeliveryOnlyManausException();
        }
        return parsed;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
