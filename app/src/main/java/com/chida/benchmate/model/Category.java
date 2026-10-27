package com.chida.benchmate.model;

public class Category {
    private long id;
    private String name;
    private long createdAt;
    private long updatedAt;
    private String createdBy;
    private String updatedBy;
    private String createdIn;
    private String updatedIn;
    private int syncStatus = 0;
    private String serverId;
    private int active = 1;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    
    public String getCreatedIn() { return createdIn; }
    public void setCreatedIn(String createdIn) { this.createdIn = createdIn; }
    
    public String getUpdatedIn() { return updatedIn; }
    public void setUpdatedIn(String updatedIn) { this.updatedIn = updatedIn; }
    
    public int getSyncStatus() { return syncStatus; }
    public void setSyncStatus(int syncStatus) { this.syncStatus = syncStatus; }
    
    public String getServerId() { return serverId; }
    public void setServerId(String serverId) { this.serverId = serverId; }
    
    public int getActive() { return active; }
    public void setActive(int active) { this.active = active; }
}
