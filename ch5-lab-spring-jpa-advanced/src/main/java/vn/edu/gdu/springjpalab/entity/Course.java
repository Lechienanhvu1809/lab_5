package vn.edu.gdu.springjpalab.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_title", nullable = false, length = 150)
    private String title;

    // mappedBy = "courses" chỉ định rằng class Student là bên làm chủ mối quan hệ này
    @ManyToMany(mappedBy = "courses")
    private Set<Students> students = new HashSet<>();

    protected Course() {}

    public Course(String title) {
        this.title = title;
    }

    // ── ĐÂY LÀ PHẦN GETTER/SETTER BỊ THIẾU ──

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // Hàm này giúp class Student hết bị lỗi đỏ
    public Set<Students> getStudents() {
        return students;
    }

    public void setStudents(Set<Students> students) {
        this.students = students;
    }
}