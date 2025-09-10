package bo.edu.ucb.ms.sales.api;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bo.edu.ucb.ms.sales.bl.CompleSaleBl;
import bo.edu.ucb.ms.sales.dto.ProductDto;
import bo.edu.ucb.ms.sales.dto.SaleDto;
import bo.edu.ucb.ms.sales.entity.Sale;

@RestController
@RequestMapping("/api/sales/journal")
public class salesAPI {


    @Autowired 
    private CompleSaleBl compleSaleBl;

    @PostMapping
    public Sale createSale(@RequestBody SaleDto saleDto) {
        // Mapear SaleDto a ProductDto
        ProductDto productDto = new ProductDto();
        productDto.setId(saleDto.getProductId());
        productDto.setPrice(saleDto.getUnitPrice());

        Integer quantity = saleDto.getQuantity();
        return compleSaleBl.createAndSaveSale(productDto, quantity);
    }
}
