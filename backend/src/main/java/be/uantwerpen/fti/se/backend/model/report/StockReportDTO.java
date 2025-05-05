package be.uantwerpen.fti.se.backend.model.report;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockReportDTO {
    private Long productId;
    private String productName;
    private int totalAdded;
    private int totalStock;
    private int totalSold;

    public StockReportDTO(Long productId, String productName, int totalAdded, int totalStock, int totalSold) {
        this.productId = productId;
        this.productName = productName;
        this.totalAdded = totalAdded;
        this.totalStock = totalStock;
        this.totalSold = totalSold;
    }
    public StockReportDTO(){}
}

