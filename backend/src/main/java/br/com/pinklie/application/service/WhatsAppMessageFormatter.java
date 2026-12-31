package br.com.pinklie.application.service;

import br.com.pinklie.domain.model.AdminOrder;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class WhatsAppMessageFormatter {

    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    public String format(AdminOrder order) {
        StringBuilder message = new StringBuilder();
        message.append("Pedido ").append(order.orderNumber()).append('\n');
        if (order.customerName() != null && !order.customerName().isBlank()) {
            message.append("Cliente: ").append(order.customerName()).append('\n');
        }
        if (order.customerWhatsapp() != null && !order.customerWhatsapp().isBlank()) {
            message.append("WhatsApp: ").append(order.customerWhatsapp()).append('\n');
        }
        message.append("Itens:\n");
        for (AdminOrder.Item item : order.items()) {
            message.append("- ")
                    .append(item.productName())
                    .append(" | ")
                    .append(item.color())
                    .append(" | ")
                    .append(item.size())
                    .append(" | ")
                    .append(item.quantity())
                    .append(" x ")
                    .append(currency.format(item.unitPrice()))
                    .append('\n');
        }
        message.append("Total: ").append(currency.format(order.total()));
        if (order.street() != null && !order.street().isBlank()) {
            message.append('\n')
                    .append("Endereço: ")
                    .append(order.street())
                    .append(", ")
                    .append(order.number())
                    .append(" - ")
                    .append(order.neighborhood())
                    .append(", ")
                    .append(order.city())
                    .append("/")
                    .append(order.state())
                    .append(" CEP ")
                    .append(order.cep());
        }
        return message.toString();
    }

    public String contactUrl(String storeNumber, String text) {
        return "https://wa.me/" + storeNumber + "?text=" + java.net.URLEncoder.encode(text, java.nio.charset.StandardCharsets.UTF_8);
    }

    public String money(BigDecimal value) {
        return currency.format(value);
    }
}
