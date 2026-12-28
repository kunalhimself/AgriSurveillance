package com.agri.surveillance.models;

public class Alert {
    private String id;
    private String type;
    private String time;
    private String date;
    private String snapshotUrl;
    private long timestamp;

    public Alert() {}

    public Alert(String id, String type, String time, String date,
                 String snapshotUrl, long timestamp) {
        this.id = id;
        this.type = type;
        this.time = time;
        this.date = date;
        this.snapshotUrl = snapshotUrl;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getTime() { return time; }
    public String getDate() { return date; }
    public String getSnapshotUrl() { return snapshotUrl; }
    public long getTimestamp() { return timestamp; }

    public void setId(String id) { this.id = id; }
    public void setType(String type) { this.type = type; }
    public void setTime(String time) { this.time = time; }
    public void setDate(String date) { this.date = date; }
    public void setSnapshotUrl(String snapshotUrl) { this.snapshotUrl = snapshotUrl; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}