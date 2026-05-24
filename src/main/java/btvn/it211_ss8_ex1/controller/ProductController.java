package btvn.it211_ss8_ex1.controller;

import btvn.it211_ss8_ex1.entity.dto.StockRequest;
import btvn.it211_ss8_ex1.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping("/stock-in")
    public ResponseEntity<String> stockIn(@RequestHeader("X-User") String user,
                                          @RequestHeader("X-Role") String role,
                                          @Valid @RequestBody StockRequest request) {
        productService.stockIn(request.getSku(), request.getQuantity(), user, role);
        return ResponseEntity.ok("Nhập kho thành công");
    }

    @PostMapping("/stock-out")
    public ResponseEntity<String> stockOut(@RequestHeader("X-User") String user,
                                           @RequestHeader("X-Role") String role,
                                           @Valid @RequestBody StockRequest request) {
        productService.stockOut(request.getSku(), request.getQuantity(), user, role);
        return ResponseEntity.ok("Xuất kho thành công");
    }

    @GetMapping("/inspect")
    public ResponseEntity<?> inspectInventory(@RequestHeader("X-User") String user,
                                              @RequestHeader("X-Role") String role) {
        return ResponseEntity.ok(productService.inspectInventory());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@RequestHeader("X-User") String user,
                                                @RequestHeader("X-Role") String role,
                                                @PathVariable Long id) {
        productService.deleteProduct(id, user, role);
        return ResponseEntity.ok("Đã xóa sản phẩm");
    }
}
