package s25.cs151.application.model;

public class OfficeHoursSchedule {
    private String studentName;
    private String scheduleDate;
    private String timeSlot;
    private String course;
    private String reason;
    private String comment;

    public OfficeHoursSchedule(String studentName, String scheduleDate, String timeSlot, String course, String reason, String comment) {
        this.studentName = studentName;
        this.scheduleDate = scheduleDate;
        this.timeSlot = timeSlot;
        this.course = course;
        this.reason = reason;
        this.comment = comment;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getScheduleDate() {
        return scheduleDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public String getCourse() {
        return course;
    }

    public String getReason() {
        return reason;
    }

    public String getComment() {
        return comment;
    }
}