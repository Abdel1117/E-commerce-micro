package com.example.productservice.controller;

import com.example.productservice.dto.ProductResponse;
import com.example.productservice.exception.ProductNotFoundException;
import com.example.productservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A "slice" test: {@code @WebMvcTest} starts only the web layer (this controller, JSON
 * conversion, validation, the @RestControllerAdvice): no database, no services.
 * The service is replaced by a Mockito mock. FastAPI analogy: TestClient plus
 * {@code app.dependency_overrides[get_service] = fake_service}.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void getProduct_returnsProductJson() throws Exception {
        given(productService.findById(1L)).willReturn(sampleProduct());

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Wireless Headphones"))
                .andExpect(jsonPath("$.price").value(89.99))
                .andExpect(jsonPath("$.categoryName").value("Electronics"));
    }

    @Test
    void getProduct_unknownId_returns404ProblemDetail() throws Exception {
        given(productService.findById(99L)).willThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Product not found"))
                .andExpect(jsonPath("$.detail").value("Product 99 not found"));
    }

    @Test
    void createProduct_invalidBody_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "price": -5, "stock": 3}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.price").exists())
                .andExpect(jsonPath("$.errors.categoryId").exists());

        verifyNoInteractions(productService); // validation rejected it before the controller ran
    }

    @Test
    void createProduct_validBody_returns201WithLocation() throws Exception {
        given(productService.create(any())).willReturn(sampleProduct());

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Wireless Headphones", "price": 89.99, "stock": 25, "categoryId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/products/1")))
                .andExpect(jsonPath("$.id").value(1));
    }

    private static ProductResponse sampleProduct() {
        return new ProductResponse(1L, "Wireless Headphones", "Noise cancelling", new BigDecimal("89.99"),
                25, 1L, "Electronics", Instant.parse("2026-01-01T10:00:00Z"), 0L);
    }
}
