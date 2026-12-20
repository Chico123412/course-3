package com.university.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Enrollment {
    private int        id;
    private int        studentId;
    private int        courseId;
    private BigDecimal grade;
    private LocalDate  enrolledAt;

    public Enrollment() {}
    public Enrollment(int studentId, int courseId) {
        this.studentId = studentId;
        this.courseId  = courseId;
    }

    public int        getId()                  { return id; }
    public void       setId(int id)            { this.id = id; }
    public int        getStudentId()           { return studentId; }
    public void       setStudentId(int s)      { this.studentId = s; }
    public int        getCourseId()            { return courseId; }
    public void       setCourseId(int c)       { this.courseId = c; }
    public BigDecimal getGrade()               { return grade; }
    public void       setGrade(BigDecimal g)   { this.grade = g; }
    public LocalDate  getEnrolledAt()          { return enrolledAt; }
    public void       setEnrolledAt(LocalDate d){ this.enrolledAt = d; }

    @Override
    public String toString() {
        return String.format("Enrollment{id=%d, studentId=%d, courseId=%d, grade=%s}",
                id, studentId, courseId, grade);
    }
}
