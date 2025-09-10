package bo.edu.ucb.ms.warehouse.bl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import bo.edu.ucb.ms.warehouse.entity.Product;
import bo.edu.ucb.ms.warehouse.repository.ProductRepository;

@Service
public class ProductStockBl {

    @Autowired
    private ProductRepository productRepository;

    public Product getProductById(Integer id) {
        Product product = productRepository.findById(id).orElse(null);
        return product;
    }

    /**
     * Updates the stock information of a product
     * 
     * @param product The product with updated stock information
     * @return The updated Product entity
     * @throws IllegalArgumentException if product is null or has invalid data
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public Product updateProductStock(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        if (product.getId() == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }

        // Verify the product exists in the database
        if (!productRepository.existsById(product.getId())) {
            throw new IllegalArgumentException("Product with ID " + product.getId() + " not found");
        }

        // Validate stock quantity is not negative
        if (product.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }

        // Save and return the updated product
        return productRepository.save(product);
    }

    /**
     * Revierte el stock de un producto sumando la cantidad indicada.
     * 
     * @param productoId ID del producto
     * @param cantidad   Cantidad a revertir (sumar al stock)
     * @return true si la reversa fue exitosa, false en caso contrario
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public boolean revertirStock(Long productoId, Integer cantidad) {
        Product product = productRepository.findById(productoId.intValue()).orElse(null);
        if (product == null || cantidad == null || cantidad <= 0) {
            return false;
        }
        product.setStockQuantity(product.getStockQuantity() + cantidad);
        productRepository.save(product);
        return true;
    }

}
