package vn.edu.gdu.springjpalab.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Students {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    // Default constructor (Bắt buộc cho JPA)
    public Students() {}

    public Students(String name, String email) {
        this.name = name;
        this.email = email;
    }

    // Getters và Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    // ── Bổ sung thuộc tính quan hệ (Chương 5) ──
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "student_course", // Tên bảng liên kết trung gian tự sinh
            joinColumns = @JoinColumn(name = "student_id"), // Khóa ngoại trỏ về bảng hiện Students(students)
    inverseJoinColumns = @JoinColumn(name = "course_id") // Khóa ngoại trỏ về bảng đối Students(courses)
    )
    private java.util.Set<Course> courses = new java.util.HashSet<>();
    // Hàm tiện ích hỗ trợ liên kết dữ liệu hai chiều nhanh chóng
    public void enrollInCourse(Course course) {
        this.courses.add(course);
        course.getStudents().add(this);
    }
    public java.util.Set<Course> getCourses() { return courses; }
    public void setCourses(java.util.Set<Course> courses) { this.courses = courses; }
    }