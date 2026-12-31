package br.com.pinklie.application.dto;

public record WhatsAppOrderRequest(
        String customerName,
        String whatsapp,
        Address address
) {
    public record Address(
            String cep,
            String street,
            String number,
            String district,
            String neighborhood,
            String city,
            String state
    ) {
        public String resolvedNeighborhood() {
            if (neighborhood != null && !neighborhood.isBlank()) {
                return neighborhood;
            }
            return district;
        }
    }
}
