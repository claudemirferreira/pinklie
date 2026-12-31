package br.com.pinklie.infrastructure.config;

import br.com.pinklie.application.usecase.AddCartItemUseCase;
import br.com.pinklie.application.usecase.AssertMinOrderUseCase;
import br.com.pinklie.application.usecase.GetCartUseCase;
import br.com.pinklie.application.usecase.GetProductDetailUseCase;
import br.com.pinklie.application.usecase.ListActiveProductsUseCase;
import br.com.pinklie.application.usecase.ListCatalogFiltersUseCase;
import br.com.pinklie.application.usecase.LoginUseCase;
import br.com.pinklie.application.usecase.MergeCartUseCase;
import br.com.pinklie.application.usecase.PlaceOrderUseCase;
import br.com.pinklie.application.usecase.QuoteManausShippingUseCase;
import br.com.pinklie.application.usecase.RegisterCustomerUseCase;
import br.com.pinklie.application.usecase.RemoveCartItemUseCase;
import br.com.pinklie.application.usecase.SaveAddressUseCase;
import br.com.pinklie.application.usecase.SearchCatalogUseCase;
import br.com.pinklie.application.usecase.UpdateCartItemUseCase;
import br.com.pinklie.application.usecase.CreatePaymentUseCase;
import br.com.pinklie.application.usecase.ExpireUnpaidOrdersUseCase;
import br.com.pinklie.application.usecase.GetOrderPaymentUseCase;
import br.com.pinklie.application.usecase.HandlePaymentWebhookUseCase;
import br.com.pinklie.application.service.WhatsAppMessageFormatter;
import br.com.pinklie.application.usecase.AddProductImageUseCase;
import br.com.pinklie.application.usecase.CancelOrderUseCase;
import br.com.pinklie.application.usecase.ChangeOrderStatusUseCase;
import br.com.pinklie.application.usecase.ConfirmWhatsAppOrderUseCase;
import br.com.pinklie.application.usecase.CreateProductUseCase;
import br.com.pinklie.application.usecase.CreateWhatsAppOrderUseCase;
import br.com.pinklie.application.usecase.GetAdminOrderUseCase;
import br.com.pinklie.application.usecase.GetAdminProductUseCase;
import br.com.pinklie.application.usecase.GetCustomerDetailUseCase;
import br.com.pinklie.application.usecase.GetMyOrderUseCase;
import br.com.pinklie.application.usecase.GetStoreSettingsUseCase;
import br.com.pinklie.application.usecase.ListAdminCategoriesUseCase;
import br.com.pinklie.application.usecase.ListAdminOrdersUseCase;
import br.com.pinklie.application.usecase.ListAdminProductsUseCase;
import br.com.pinklie.application.usecase.ListMyOrdersUseCase;
import br.com.pinklie.application.usecase.GetStoreContactUseCase;
import br.com.pinklie.application.usecase.GetStoreRulesUseCase;
import br.com.pinklie.application.usecase.SearchCustomersUseCase;
import br.com.pinklie.application.usecase.SetProductActivationUseCase;
import br.com.pinklie.application.usecase.UpdateProductUseCase;
import br.com.pinklie.application.usecase.UpdateStoreSettingsUseCase;
import br.com.pinklie.application.usecase.UpdateWhatsAppOrderUseCase;
import br.com.pinklie.application.usecase.ValidateManausAddressUseCase;
import br.com.pinklie.domain.payment.PaymentGateway;
import br.com.pinklie.domain.repository.AdminProductRepository;
import br.com.pinklie.domain.repository.PaymentRepository;
import br.com.pinklie.domain.repository.AddressRepository;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.CategoryRepository;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.ProductRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;
import br.com.pinklie.domain.repository.UserRepository;
import br.com.pinklie.domain.repository.VariantOfferRepository;
import br.com.pinklie.domain.storage.ImageStorage;
import br.com.pinklie.domain.security.PasswordHasher;
import br.com.pinklie.domain.security.TokenIssuer;
import org.springframework.beans.factory.annotation.Value;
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

    @Bean
    GetCartUseCase getCartUseCase(CartRepository cartRepository, StoreSettingsRepository storeSettingsRepository) {
        return new GetCartUseCase(cartRepository, storeSettingsRepository);
    }

    @Bean
    AddCartItemUseCase addCartItemUseCase(
            CartRepository cartRepository,
            VariantOfferRepository variantOfferRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        return new AddCartItemUseCase(cartRepository, variantOfferRepository, storeSettingsRepository);
    }

    @Bean
    UpdateCartItemUseCase updateCartItemUseCase(
            CartRepository cartRepository,
            VariantOfferRepository variantOfferRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        return new UpdateCartItemUseCase(cartRepository, variantOfferRepository, storeSettingsRepository);
    }

    @Bean
    RemoveCartItemUseCase removeCartItemUseCase(
            CartRepository cartRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        return new RemoveCartItemUseCase(cartRepository, storeSettingsRepository);
    }

    @Bean
    MergeCartUseCase mergeCartUseCase(CartRepository cartRepository, StoreSettingsRepository storeSettingsRepository) {
        return new MergeCartUseCase(cartRepository, storeSettingsRepository);
    }

    @Bean
    AssertMinOrderUseCase assertMinOrderUseCase(
            CartRepository cartRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        return new AssertMinOrderUseCase(cartRepository, storeSettingsRepository);
    }

    @Bean
    RegisterCustomerUseCase registerCustomerUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenIssuer tokenIssuer,
            CartRepository cartRepository
    ) {
        return new RegisterCustomerUseCase(userRepository, passwordHasher, tokenIssuer, cartRepository);
    }

    @Bean
    LoginUseCase loginUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenIssuer tokenIssuer,
            CartRepository cartRepository
    ) {
        return new LoginUseCase(userRepository, passwordHasher, tokenIssuer, cartRepository);
    }

    @Bean
    ValidateManausAddressUseCase validateManausAddressUseCase() {
        return new ValidateManausAddressUseCase();
    }

    @Bean
    QuoteManausShippingUseCase quoteManausShippingUseCase(
            ValidateManausAddressUseCase validateManausAddressUseCase,
            StoreSettingsRepository storeSettingsRepository
    ) {
        return new QuoteManausShippingUseCase(validateManausAddressUseCase, storeSettingsRepository);
    }

    @Bean
    SaveAddressUseCase saveAddressUseCase(
            ValidateManausAddressUseCase validateManausAddressUseCase,
            AddressRepository addressRepository
    ) {
        return new SaveAddressUseCase(validateManausAddressUseCase, addressRepository);
    }

    @Bean
    PlaceOrderUseCase placeOrderUseCase(
            CartRepository cartRepository,
            AddressRepository addressRepository,
            OrderRepository orderRepository,
            StoreSettingsRepository storeSettingsRepository,
            ValidateManausAddressUseCase validateManausAddressUseCase
    ) {
        return new PlaceOrderUseCase(
                cartRepository,
                addressRepository,
                orderRepository,
                storeSettingsRepository,
                validateManausAddressUseCase
        );
    }

    @Bean
    CreatePaymentUseCase createPaymentUseCase(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            UserRepository userRepository,
            StoreSettingsRepository storeSettingsRepository,
            PaymentGateway paymentGateway
    ) {
        return new CreatePaymentUseCase(
                orderRepository,
                paymentRepository,
                userRepository,
                storeSettingsRepository,
                paymentGateway
        );
    }

    @Bean
    GetOrderPaymentUseCase getOrderPaymentUseCase(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            StoreSettingsRepository storeSettingsRepository,
            @Value("${pinklie.mercadopago.public-key:}") String publicKey,
            @Value("${pinklie.payments.sandbox:true}") boolean sandbox
    ) {
        return new GetOrderPaymentUseCase(
                orderRepository,
                paymentRepository,
                storeSettingsRepository,
                publicKey,
                sandbox
        );
    }

    @Bean
    HandlePaymentWebhookUseCase handlePaymentWebhookUseCase(
            PaymentGateway paymentGateway,
            PaymentRepository paymentRepository,
            OrderRepository orderRepository
    ) {
        return new HandlePaymentWebhookUseCase(paymentGateway, paymentRepository, orderRepository);
    }

    @Bean
    ExpireUnpaidOrdersUseCase expireUnpaidOrdersUseCase(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        return new ExpireUnpaidOrdersUseCase(orderRepository, paymentRepository, storeSettingsRepository);
    }

    @Bean
    WhatsAppMessageFormatter whatsAppMessageFormatter() {
        return new WhatsAppMessageFormatter();
    }

    @Bean
    GetStoreContactUseCase getStoreContactUseCase(StoreSettingsRepository storeSettingsRepository) {
        return new GetStoreContactUseCase(storeSettingsRepository);
    }

    @Bean
    GetStoreRulesUseCase getStoreRulesUseCase(StoreSettingsRepository storeSettingsRepository) {
        return new GetStoreRulesUseCase(storeSettingsRepository);
    }

    @Bean
    CreateWhatsAppOrderUseCase createWhatsAppOrderUseCase(
            CartRepository cartRepository,
            OrderRepository orderRepository,
            StoreSettingsRepository storeSettingsRepository,
            UserRepository userRepository,
            ValidateManausAddressUseCase validateManausAddressUseCase,
            WhatsAppMessageFormatter whatsAppMessageFormatter
    ) {
        return new CreateWhatsAppOrderUseCase(
                cartRepository,
                orderRepository,
                storeSettingsRepository,
                userRepository,
                validateManausAddressUseCase,
                whatsAppMessageFormatter
        );
    }

    @Bean
    GetAdminOrderUseCase getAdminOrderUseCase(OrderRepository orderRepository) {
        return new GetAdminOrderUseCase(orderRepository);
    }

    @Bean
    UpdateWhatsAppOrderUseCase updateWhatsAppOrderUseCase(OrderRepository orderRepository) {
        return new UpdateWhatsAppOrderUseCase(orderRepository);
    }

    @Bean
    ConfirmWhatsAppOrderUseCase confirmWhatsAppOrderUseCase(OrderRepository orderRepository) {
        return new ConfirmWhatsAppOrderUseCase(orderRepository);
    }

    @Bean
    CancelOrderUseCase cancelOrderUseCase(OrderRepository orderRepository) {
        return new CancelOrderUseCase(orderRepository);
    }

    @Bean
    ListMyOrdersUseCase listMyOrdersUseCase(OrderRepository orderRepository) {
        return new ListMyOrdersUseCase(orderRepository);
    }

    @Bean
    GetMyOrderUseCase getMyOrderUseCase(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        return new GetMyOrderUseCase(orderRepository, paymentRepository);
    }

    @Bean
    ListAdminProductsUseCase listAdminProductsUseCase(AdminProductRepository adminProductRepository) {
        return new ListAdminProductsUseCase(adminProductRepository);
    }

    @Bean
    GetAdminProductUseCase getAdminProductUseCase(AdminProductRepository adminProductRepository) {
        return new GetAdminProductUseCase(adminProductRepository);
    }

    @Bean
    CreateProductUseCase createProductUseCase(AdminProductRepository adminProductRepository) {
        return new CreateProductUseCase(adminProductRepository);
    }

    @Bean
    UpdateProductUseCase updateProductUseCase(AdminProductRepository adminProductRepository) {
        return new UpdateProductUseCase(adminProductRepository);
    }

    @Bean
    SetProductActivationUseCase setProductActivationUseCase(AdminProductRepository adminProductRepository) {
        return new SetProductActivationUseCase(adminProductRepository);
    }

    @Bean
    AddProductImageUseCase addProductImageUseCase(AdminProductRepository adminProductRepository, ImageStorage imageStorage) {
        return new AddProductImageUseCase(adminProductRepository, imageStorage);
    }

    @Bean
    ListAdminCategoriesUseCase listAdminCategoriesUseCase(AdminProductRepository adminProductRepository) {
        return new ListAdminCategoriesUseCase(adminProductRepository);
    }

    @Bean
    GetStoreSettingsUseCase getStoreSettingsUseCase(StoreSettingsRepository storeSettingsRepository) {
        return new GetStoreSettingsUseCase(storeSettingsRepository);
    }

    @Bean
    UpdateStoreSettingsUseCase updateStoreSettingsUseCase(StoreSettingsRepository storeSettingsRepository) {
        return new UpdateStoreSettingsUseCase(storeSettingsRepository);
    }

    @Bean
    ListAdminOrdersUseCase listAdminOrdersUseCase(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        return new ListAdminOrdersUseCase(orderRepository, paymentRepository);
    }

    @Bean
    ChangeOrderStatusUseCase changeOrderStatusUseCase(OrderRepository orderRepository) {
        return new ChangeOrderStatusUseCase(orderRepository);
    }

    @Bean
    SearchCustomersUseCase searchCustomersUseCase(UserRepository userRepository) {
        return new SearchCustomersUseCase(userRepository);
    }

    @Bean
    GetCustomerDetailUseCase getCustomerDetailUseCase(
            UserRepository userRepository,
            AddressRepository addressRepository,
            OrderRepository orderRepository
    ) {
        return new GetCustomerDetailUseCase(userRepository, addressRepository, orderRepository);
    }
}
