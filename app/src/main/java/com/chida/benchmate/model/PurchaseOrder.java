package com.chida.benchmate.model;

public class PurchaseOrder {
    public long id;
    public String status;
    public long createdAt;
    public long updatedAt;
    public String createdBy;
    public String updatedBy;
    public String createdIn;
    public String updatedIn;
    public int syncStatus;
    public String serverId;
    
    public int itemCount; // transient
    public int totalOrdered; // transient
    public int totalReceived; // transient
    
    public PurchaseOrder() {}
}
