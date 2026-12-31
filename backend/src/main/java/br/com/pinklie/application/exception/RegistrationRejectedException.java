package br.com.pinklie.application.exception;

import java.util.Map;

public class RegistrationRejectedException extends RuntimeException {

    private final Map<String, String> fields;

    public RegistrationRejectedException(Map<String, String> fields) {
        super("Cadastro recusado");
        this.fields = fields;
    }

    public Map<String, String> fields() {
        return fields;
    }
}
