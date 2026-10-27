package com.chida.benchmate.model;

public class SyncQueueItem {
    public long id;
    public String operation;
    public String entity;
    public String entityId;
    public String payload;
    public long createdAt;
    public int retryCount;
    public int status;
    public String lastError;

    public SyncQueueItem() {
    }
}
