package com.chida.benchmate.model;

public class InventoryItem {
    public long id;
    public String name;
    public String category;
    public double quantity;
    public String unit;
    public Long unitId;
    public String location;
    public Long locationId;
    public String box;
    public String bin;
    public String barcode;
    public String qrCode;
    public String description;
    public String notes;
    public long updatedAt;
    public int syncStatus;
    public String serverId;
    public double moq;
    public double minimumStockQuantity;
    public Long purchaseSourceId;
    public String purchaseUrl;
    public InventoryItem() {
    }

    @Override
    public String toString() {
        return name + " (Qty: " + quantity + ")\nLocation: " + location;
    }
}
