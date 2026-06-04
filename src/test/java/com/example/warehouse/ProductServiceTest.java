package com.example.warehouse;

import com.example.bt2.model.Product;
import com.example.bt2.repository.ProductRepository;
import com.example.bt2.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final String PRODUCT_ID = "P001";

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product(PRODUCT_ID, 10);
    }

    @Test
    @DisplayName("Happy path: thêm số lượng vào sản phẩm hiện có")
    void shouldIncreaseStockAndSave() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        int result = productService.updateStock(PRODUCT_ID, 5);

        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getStockQuantity()).isEqualTo(15);
    }

    @Test
    @DisplayName("Happy path: trừ số lượng hợp lệ")
    void shouldDecreaseStockAndSave() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        int result = productService.updateStock(PRODUCT_ID, -4);

        assertThat(result).isEqualTo(6);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Unhappy path: trừ vượt tồn kho hiện có")
    void shouldRejectWhenStockWouldBeNegative() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock(PRODUCT_ID, -11))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Unhappy path: sản phẩm không tồn tại")
    void shouldRejectWhenProductNotFound() {
        when(productRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("UNKNOWN", 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("save phải được gọi đúng sau khi cập nhật thành công")
    void shouldPersistProductAfterSuccessfulUpdate() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.updateStock(PRODUCT_ID, 3);

        verify(productRepository).findById(PRODUCT_ID);
        verify(productRepository).save(product);
    }
}
