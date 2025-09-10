package bo.edu.ucb.ms.sales.bl;

import bo.edu.ucb.ms.sales.dto.JournalDto;
import bo.edu.ucb.ms.sales.dto.ProductDto;
import bo.edu.ucb.ms.sales.entity.Sale;
import bo.edu.ucb.ms.sales.repository.SaleRepository;
import bo.edu.ucb.ms.sales.client.AccountingClient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import bo.edu.ucb.ms.sales.client.WarehouseClient;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
public class CompleSaleBl {

    @Autowired
    private SaleRepository saleRepository;


    @Autowired
    private WarehouseClient warehouseClient;


    @Autowired
    private AccountingClient accountingClient;

    private final RestTemplate restTemplate = new RestTemplate();

    // URL de los endpoints de reversa (ajusta según tu configuración)
    // private final String warehouseRevertUrl = "http://localhost:8082/api/warehouse/journal/revertirStock";
    private final String accountingRevertUrl = "http://localhost:8083/api/accounting/revertirMovimiento";

    /**
     * Creates a new Sale based on ProductDto information
     * 
     * @param productDto The product information to create a sale for
     * @param productId  The ID of the product being sold
     * @param quantity   The quantity to sell
     * @return The created Sale entity
     */
    private Sale createSale(ProductDto productDto, Integer productId, Integer quantity) {
        if (productDto == null) {
            throw new IllegalArgumentException("ProductDto cannot be null");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        // Generate a unique sale number
        String saleNumber = "SALE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Create the sale - assuming productId will be set separately or retrieved from
        // a product service
        Sale sale = new Sale();
        sale.setSaleNumber(saleNumber);
        sale.setProductId(productId);
        sale.setQuantity(quantity);
        sale.setUnitPrice(productDto.getPrice());

        // Calculate total amount
        BigDecimal totalAmount = productDto.getPrice().multiply(BigDecimal.valueOf(quantity));
        sale.setTotalAmount(totalAmount);

        return sale;
    }

    /**
     * Creates and persists a new Sale based on ProductDto information
     * 
     * @param productDto The product information to create a sale for
     * @param productId  The ID of the product being sold
     * @param quantity   The quantity to sell
     * @return The persisted Sale entity with generated ID
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public Sale createAndSaveSale(ProductDto productDto, Integer quantity) {

        // Obtener producto usando Feign Client
        ProductDto product = warehouseClient.getProductById(productDto.getId());

        if (product == null) {
            throw new IllegalArgumentException("Product with ID " + productDto.getId() + " not found");
        }

        if (product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available: " + product.getStockQuantity() + ", Requested: " + quantity);
        }

        // Create the sale
        Sale sale = createSale(productDto, productDto.getId(), quantity);

        try {

            // Disminuye el stock del producto y actualiza vía Feign
            product.setStockQuantity(product.getStockQuantity() - quantity);
            warehouseClient.updateProductStock(product);

            // Registra el diario contable
            registerSaleInJournal(sale);

            // Persist the sale
            return saleRepository.save(sale);

        } catch (Exception e) {
            // Rollback automático
            // Revertir stock en warehouse
            try {
                Map<String, Object> warehouseRequest = Map.of(
                        "productoId", productDto.getId().longValue(),
                        "cantidad", quantity);
                // TODO: Corregir la URL y el uso de este endpoint según la API real del warehouse
                // restTemplate.postForObject(warehouseRevertUrl, warehouseRequest, String.class);
            } catch (Exception ex) {
                System.err.println("Error al revertir stock en warehouse: " + ex.getMessage());
            }

            // Revertir movimiento en accounting
            try {
                Map<String, Object> accountingRequest = Map.of(
                        "saleNumber", sale.getSaleNumber(),
                        "amount", sale.getTotalAmount());
                restTemplate.postForObject(accountingRevertUrl, accountingRequest, String.class);
            } catch (Exception ex) {
                System.err.println("Error al revertir movimiento en accounting: " + ex.getMessage());
            }

            // Eliminar venta si fue creada
            if (sale.getId() != null) {
                saleRepository.deleteById(sale.getId());
            }

            throw new RuntimeException("Error en la transacción, se realizó rollback");
        }

    }

    /**
     * Registers accounting entries for a sale transaction
     * Creates debit entry for Accounts Receivable and credit entry for Sales
     * Revenue
     * 
     * @param sale The sale to register in the journal
     */
    private void registerSaleInJournal(Sale sale) {
        // Constants for account codes and names
        final String ACCOUNTS_RECEIVABLE_CODE = "1200";
        final String ACCOUNTS_RECEIVABLE_NAME = "Cuentas por Cobrar";
        final String SALES_REVENUE_CODE = "4100";
        final String SALES_REVENUE_NAME = "Ingresos por Ventas";
        final String CREATED_BY = "SISTEMA_VENTAS";
        final String DEPARTMENT = "VENTAS";

        // Create debit entry for Accounts Receivable
        JournalDto debitDto = new JournalDto(
                ACCOUNTS_RECEIVABLE_CODE,
                ACCOUNTS_RECEIVABLE_NAME,
                "Venta - " + sale.getSaleNumber() + " - Producto ID: " + sale.getProductId(),
                sale.getTotalAmount(),
                "D", // Debit
                CREATED_BY);
        debitDto.setReferenceNumber(sale.getSaleNumber());
        debitDto.setDepartment(DEPARTMENT);
        debitDto.setTransactionDate(LocalDate.now());
        debitDto.setNotes("Registro automático por venta de producto");

        // Create credit entry for Sales Revenue
        JournalDto creditDto = new JournalDto(
                SALES_REVENUE_CODE,
                SALES_REVENUE_NAME,
                "Venta - " + sale.getSaleNumber() + " - Producto ID: " + sale.getProductId(),
                sale.getTotalAmount(),
                "C", // Credit
                CREATED_BY);
        creditDto.setReferenceNumber(sale.getSaleNumber());
        creditDto.setDepartment(DEPARTMENT);
        creditDto.setTransactionDate(LocalDate.now());
        creditDto.setNotes("Registro automático por venta de producto");

        // Registrar ambos asientos contables vía Feign
        try {

            accountingClient.registerJournal(debitDto);
            accountingClient.registerJournal(creditDto);

            // Log successful registration (opcional)
            System.out.println("Registered journal entries for sale " + sale.getSaleNumber());
        } catch (Exception e) {
            // Log error but don't fail the sale transaction
            System.err.println(
                    "Error registering journal entries for sale " + sale.getSaleNumber() + ": " + e.getMessage());
            // En producción, podrías implementar compensación o reintentos
        }
    }

    /**
     * Finds a sale by its sale number
     * 
     * @param saleNumber The unique sale number
     * @return The Sale entity if found, null otherwise
     */
    public Sale findBySaleNumber(String saleNumber) {
        return saleRepository.findBySaleNumber(saleNumber).orElse(null);
    }
}
