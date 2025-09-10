package bo.edu.ucb.ms.sales.client;

import bo.edu.ucb.ms.sales.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "warehouse", url = "http://localhost:8082")
public interface WarehouseClient {
    @GetMapping("/api/warehouse/product/{id}")
    ProductDto getProductById(@PathVariable("id") Integer id);

    @PutMapping("/api/warehouse/product")
    void updateProductStock(@RequestBody ProductDto productDto);
}
