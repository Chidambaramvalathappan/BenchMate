package com.chida.benchmate.model;

public class PurchaseOrderItem {
    public long id;
    public long purchaseOrderId;
    public long inventoryId;
    public double quantitySuggested;
    public double quantityOrdered;
    public double quantityReceived;
    public long createdAt;
    public long updatedAt;
    public String createdBy;
    public String updatedBy;
    public String createdIn;
    public String updatedIn;
    public int syncStatus;
    public String serverId;
    
    // Transients for UI
    public String inventoryName;
    public String inventoryCategory;
    public String inventoryLocation;
    public double currentStock;
    public double minimumStockQuantity;
    public double moq;

    public PurchaseOrderItem() {}
}
