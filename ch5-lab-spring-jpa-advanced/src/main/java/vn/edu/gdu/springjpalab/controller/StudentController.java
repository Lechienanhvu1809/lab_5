package vn.edu.gdu.springjpalab.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.gdu.springjpalab.entity.Course;
import vn.edu.gdu.springjpalab.entity.Students;
import vn.edu.gdu.springjpalab.repository.CourseRepository;
import vn.edu.gdu.springjpalab.repository.StudentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    // BỔ SUNG: Khai báo thêm CourseRepository để thao tác với bảng Khóa học
    @Autowired
    private CourseRepository courseRepository;

    // 1. Lấy danh sách toàn bộ sinh viên (READ)
    @GetMapping
    public List<Students> getAllStudents() {
        return studentRepository.findAll();
    }

    // 2. Lấy thông tin 1 sinh viên theo ID (READ)
    @GetMapping("/{id}")
    public Students getStudentById(@PathVariable("id") Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên với ID: " + id));
    }

    // 3. Thêm một sinh viên mới (CREATE)
    @PostMapping
    public Students createStudent(@RequestBody Students students) {
        return studentRepository.save(students);
    }

    // 4. Cập nhật thông tin sinh viên (UPDATE)
    @PutMapping("/{id}")
    public Students updateStudent(@PathVariable("id") Long id, @RequestBody Students studentsDetails) {
        return studentRepository.findById(id).map(students -> {
            students.setName(studentsDetails.getName());
            students.setEmail(studentsDetails.getEmail());
            return studentRepository.save(students);
        }).orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên với ID: " + id));
    }

    // 5. Xóa một sinh viên (DELETE)
    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable("id") Long id) {
        if (!studentRepository.existsById(id)) {
            return "Không tìm thấy sinh viên để xóa!";
        }
        studentRepository.deleteById(id);
        return "Đã xóa sinh viên thành công!";
    }

    // =====================================================================
    // CÁC API BỔ SUNG CHO BÀI TẬP ĐĂNG KÝ MÔN HỌC (MANY-TO-MANY)
    // =====================================================================

    // 6. Tạo mới Khóa học (Để bạn có Khóa học mà test)
    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseRepository.save(course));
    }

    // 7. API Đăng ký môn học cho Sinh viên
    @PostMapping("/{studentId}/enroll/{courseId}")
    @Transactional
    public ResponseEntity<String> enrollCourse(@PathVariable("studentId") Long studentId, @PathVariable("courseId") Long courseId) {

        // Tìm Sinh viên
        Optional<Students> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy Sinh viên ID: " + studentId);
        }

        // Tìm Khóa học
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        if (courseOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy Khóa học ID: " + courseId);
        }

        // Thực hiện liên kết
        Students student = studentOpt.get();
        Course course = courseOpt.get();

        student.enrollInCourse(course); // Gọi hàm tiện ích bạn đã viết trong file Students.java
        studentRepository.save(student); // JPA tự động lưu dữ liệu vào bảng trung gian student_course

        return ResponseEntity.ok("Sinh viên '" + student.getName() + "' đã đăng ký thành công khóa học '" + course.getTitle() + "'");
    }
}