package btvn.it211_ss8_ex1.service;

import btvn.it211_ss8_ex1.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public void stockIn(String sku, Integer quantity, String username, String role) {
        int updated = productRepository.addStock(sku, quantity);
        if (updated == 0) {
            throw new RuntimeException("Sản phẩm không tồn tại với SKU: " + sku);
        }
    }

    public void stockOut(String sku, Integer quantity, String username, String role) {
        int updated = productRepository.deductStock(sku, quantity);
        if (updated == 0) {
            throw new RuntimeException("Sản phẩm không tồn tại hoặc số lượng tồn kho không đủ để xuất!");
        }
    }

    public void deleteProduct(Long id, String username, String role) {
        productRepository.deleteById(id);
    }

    public Map<String, Object> inspectInventory() {
        return productRepository.getInventoryStats();
    }
}
