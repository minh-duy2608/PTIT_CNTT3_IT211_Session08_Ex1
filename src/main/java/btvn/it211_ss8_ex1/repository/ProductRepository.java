package btvn.it211_ss8_ex1.repository;

import btvn.it211_ss8_ex1.entity.InventoryLog;
import btvn.it211_ss8_ex1.entity.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Trả về số lượng bản ghi được update (1 = thành công, 0 = thất bại)
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.quantity = p.quantity + :qty WHERE p.sku = :sku")
    int addStock(@Param("sku") String sku, @Param("qty") Integer quantity);

    // Chặn xuất lố hàng ngay tại DB (p.quantity >= :qty)
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.quantity = p.quantity - :qty WHERE p.sku = :sku AND p.quantity >= :qty")
    int deductStock(@Param("sku") String sku, @Param("qty") Integer quantity);

    // JPQL dùng cho tính toán kiểm kê
    @Query("SELECT new map(SUM(p.quantity) as totalQuantity, SUM(p.quantity * p.price) as totalValue) FROM Product p")
    Map<String, Object> getInventoryStats();
}

