package bo.edu.ucb.ms.warehouse.api;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import bo.edu.ucb.ms.warehouse.dto.ProductDto;
import bo.edu.ucb.ms.warehouse.entity.Product;
import bo.edu.ucb.ms.warehouse.bl.ProductStockBl;

import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/warehouse")
public class warehouseAPI {

    @Autowired
    private ProductStockBl registerJournal;

    /*
     * @PostMapping
     * public Product createJournal(@RequestBody ProductDto journalDto) {
     * return registerJournal.registerJournal(journalDto);
     * }
     */
    // Endpoint para obtener producto por id
    @GetMapping("/product/{id}")
    public ProductDto getProductById(@PathVariable Integer id) {
        System.out.println("ID recibido: " + id);
        Product product = registerJournal.getProductById(id);
        if (product == null) {
            return null;
        }
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        return dto;
    }

    // Endpoint para revertir el stock
    @PostMapping("/revertirStock")
    public String revertirStock(@RequestBody Map<String, Object> request) {
        Long productoId = Long.valueOf(request.get("productoId").toString());
        Integer cantidad = Integer.valueOf(request.get("cantidad").toString());
        boolean resultado = registerJournal.revertirStock(productoId, cantidad);
        if (resultado) {
            return "Stock revertido correctamente";
        } else {
            return "No se pudo revertir el stock";
        }
    }

    // Endpoint para actualizar el stock del producto (PUT)
    @PutMapping("/product")
    public ProductDto updateProductStock(@RequestBody ProductDto productDto) {
        // Convertir ProductDto a Product
        Product product = new Product();
        product.setId(productDto.getId());
        product.setName(productDto.getName());
        product.setPrice(productDto.getPrice());
        product.setStockQuantity(productDto.getStockQuantity());
        // Puedes mapear más campos si es necesario
        Product updated = registerJournal.updateProductStock(product);
        // Devolver el ProductDto actualizado
        ProductDto updatedDto = new ProductDto();
        updatedDto.setId(updated.getId());
        updatedDto.setName(updated.getName());
        updatedDto.setPrice(updated.getPrice());
        updatedDto.setStockQuantity(updated.getStockQuantity());
        return updatedDto;
    }
}
