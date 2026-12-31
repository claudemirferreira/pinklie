package br.com.pinklie.api;

import br.com.pinklie.application.dto.AdminCategoryResponse;
import br.com.pinklie.application.dto.AdminProductRequest;
import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.application.dto.ProductActivationRequest;
import br.com.pinklie.application.usecase.AddProductImageUseCase;
import br.com.pinklie.application.usecase.CreateProductUseCase;
import br.com.pinklie.application.usecase.GetAdminProductUseCase;
import br.com.pinklie.application.usecase.ListAdminCategoriesUseCase;
import br.com.pinklie.application.usecase.ListAdminProductsUseCase;
import br.com.pinklie.application.usecase.SetProductActivationUseCase;
import br.com.pinklie.application.usecase.UpdateProductUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
public class AdminProductController {

    private final ListAdminProductsUseCase listAdminProductsUseCase;
    private final GetAdminProductUseCase getAdminProductUseCase;
    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final SetProductActivationUseCase setProductActivationUseCase;
    private final AddProductImageUseCase addProductImageUseCase;
    private final ListAdminCategoriesUseCase listAdminCategoriesUseCase;

    public AdminProductController(
            ListAdminProductsUseCase listAdminProductsUseCase,
            GetAdminProductUseCase getAdminProductUseCase,
            CreateProductUseCase createProductUseCase,
            UpdateProductUseCase updateProductUseCase,
            SetProductActivationUseCase setProductActivationUseCase,
            AddProductImageUseCase addProductImageUseCase,
            ListAdminCategoriesUseCase listAdminCategoriesUseCase
    ) {
        this.listAdminProductsUseCase = listAdminProductsUseCase;
        this.getAdminProductUseCase = getAdminProductUseCase;
        this.createProductUseCase = createProductUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.setProductActivationUseCase = setProductActivationUseCase;
        this.addProductImageUseCase = addProductImageUseCase;
        this.listAdminCategoriesUseCase = listAdminCategoriesUseCase;
    }

    @GetMapping("/api/admin/products")
    public List<AdminProductResponse> list() {
        return listAdminProductsUseCase.execute();
    }

    @PostMapping("/api/admin/products")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProductResponse create(@RequestBody AdminProductRequest request) {
        return createProductUseCase.execute(request);
    }

    @GetMapping("/api/admin/products/{id}")
    public AdminProductResponse get(@PathVariable UUID id) {
        return getAdminProductUseCase.execute(id);
    }

    @PutMapping("/api/admin/products/{id}")
    public AdminProductResponse update(@PathVariable UUID id, @RequestBody AdminProductRequest request) {
        return updateProductUseCase.execute(id, request);
    }

    @PatchMapping("/api/admin/products/{id}/activation")
    public AdminProductResponse activation(@PathVariable UUID id, @RequestBody ProductActivationRequest request) {
        return setProductActivationUseCase.execute(id, request.active());
    }

    @PostMapping("/api/admin/products/{id}/images")
    public AdminProductResponse image(@PathVariable UUID id, @RequestParam("file") MultipartFile file) throws IOException {
        return addProductImageUseCase.execute(id, file.getOriginalFilename(), file.getContentType(), file.getBytes());
    }

    @GetMapping("/api/admin/categories")
    public List<AdminCategoryResponse> categories() {
        return listAdminCategoriesUseCase.execute();
    }
}
