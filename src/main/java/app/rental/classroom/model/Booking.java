package app.rental.classroom.model;

import java.time.LocalDateTime;

public class Booking {
    private long id;
    private long classroomId;
    private long customerId;
    private long createdBy;
    private String classroomName;
    private String customerName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String comments;
    private BookingStatus status;

    public Booking() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getClassroomId() { return classroomId; }
    public void setClassroomId(long classroomId) {
        this.classroomId = classroomId;
    }

    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getCreatedBy() { return createdBy; }
    public void setCreatedBy(long createdBy) { this.createdBy = createdBy; }

    public String getClassroomName() { return classroomName; }
    public void setClassroomName(String classroomName) {
        this.classroomName = classroomName;
    }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "\nBooking ID: " + id +
                "\nClassroom: " + classroomName +
                "\nCustomer: " + customerName +
                "\nFrom: " + startTime +
                "\nTo: " + endTime +
                "\nComments: " + comments +
                "\nStatus: " + status;
    }
}
