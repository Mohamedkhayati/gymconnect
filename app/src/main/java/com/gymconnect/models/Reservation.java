package com.gymconnect.models;

public class Reservation {
    private String id;
    private String userId;
    private String courseId;
    private String status;   // reserved, cancelled
    private long timestamp;

    public Reservation() { }

    public Reservation(String id, String userId, String courseId, String status, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.courseId = courseId;
        this.status = status;
        this.timestamp = timestamp;
    }

    // getters and setters ...
}
