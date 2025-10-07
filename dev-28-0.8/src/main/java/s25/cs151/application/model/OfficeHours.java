package s25.cs151.application.model;

public class OfficeHours {
    private String semester;
    private int year;
    private String days;

    public OfficeHours(String semester, int year, String days) {
        this.semester = semester;
        this.year = year;
        this.days = days;
    }

    public String getSemester() {
        return semester;
    }

    public int getYear() {
        return year;
    }

    public String getDays() {
        return days;
    }
}