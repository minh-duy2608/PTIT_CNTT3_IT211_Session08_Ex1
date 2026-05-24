package btvn.it211_ss8_ex1.aspect;

import btvn.it211_ss8_ex1.entity.InventoryLog;
import btvn.it211_ss8_ex1.repository.InventoryLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryAspect {

    private final InventoryLogRepository logRepository;

    // 1. Security Check (@Before)
    // Chặn trước khi hàm deleteProduct được gọi
    @Before("execution(* btvn.it211_ss8_ex1.service.ProductService.deleteProduct(..)) && args(id, username, role)")
    public void securityCheckBeforeDelete(Long id, String username, String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Access Denied: Chỉ ADMIN mới có quyền xóa sản phẩm!");
        }
    }

    // 2. Activity Logging (@AfterReturning)
    // Ghi log chỉ khi Stock In / Stock Out chạy thành công (không ném Exception)
    @AfterReturning("execution(* btvn.it211_ss8_ex1.service.ProductService.stockIn(..)) && args(sku, quantity, username, role)")
    public void logStockIn(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_IN", quantity);
    }

    @AfterReturning("execution(* btvn.it211_ss8_ex1.service.ProductService.stockOut(..)) && args(sku, quantity, username, role)")
    public void logStockOut(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_OUT", -quantity); // Hiển thị số âm để dễ nhìn
    }

    private void saveLog(String username, String action, Integer qtyChanged) {
        InventoryLog dbLog = new InventoryLog();
        dbLog.setTimestamp(LocalDateTime.now());
        dbLog.setUsername(username);
        dbLog.setAction(action);

        String logMessage = String.format("[%s] - User: %s performed %s successfully. Quantity changed: %d",
                dbLog.getTimestamp(), username, action, qtyChanged);
        dbLog.setDetail(logMessage);

        logRepository.save(dbLog);
    }

    // 3. Performance Tracking (@Around)
    // Bọc lấy hàm inspectInventory để đo thời gian
    @Around("execution(* btvn.it211_ss8_ex1.service.ProductService.inspectInventory(..))")
    public Object trackPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // Cho phép hàm gốc chạy
        Object result = joinPoint.proceed();

        long timeTaken = System.currentTimeMillis() - startTime;
        log.info("Performance: Method {} executed in {} ms", joinPoint.getSignature().getName(), timeTaken);

        return result;
    }
}
