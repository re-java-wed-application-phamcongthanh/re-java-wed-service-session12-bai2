package com.company.project.controller;

import com.company.project.model.Course;
import com.company.project.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);
    private final CourseService courseService;

    @Autowired
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        logger.info("Gọi method: getAllCourses - Endpoint: GET /api/courses");
        try {
            return ResponseEntity.ok(courseService.getAllCourses());
        } catch (RuntimeException ex) {
            logger.error("Lỗi khi lấy danh sách Course: ", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        logger.info("Gọi method: getCourseById - Endpoint: GET /api/courses/{}", id);
        try {
            Course course = courseService.getCourseById(id);
            if (course != null) {
                return ResponseEntity.ok(course);
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException ex) {
            logger.error("Lỗi khi tìm kiếm Course theo ID: {}", id, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        logger.info("Gọi method: createCourse - Endpoint: POST /api/courses");
        try {
            if (course.getCourseName() == null || course.getInstructor() == null) {
                // Giả lập lỗi để trigger ERROR log
                throw new RuntimeException("Dữ liệu không hợp lệ: courseName hoặc instructor bị null");
            }
            Course createdCourse = courseService.createCourse(course);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCourse);
        } catch (RuntimeException ex) {
            logger.error("Lỗi khi tạo mới Course: ", ex);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        logger.info("Gọi method: updateCourse - Endpoint: PUT /api/courses/{}", id);
        try {
            Course updatedCourse = courseService.updateCourse(id, course);
            if (updatedCourse != null) {
                return ResponseEntity.ok(updatedCourse);
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException ex) {
            logger.error("Lỗi khi cập nhật Course ID: {}", id, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        logger.info("Gọi method: deleteCourse - Endpoint: DELETE /api/courses/{}", id);
        try {
            Course course = courseService.getCourseById(id);
            if (course != null) {
                courseService.deleteCourse(id);
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException ex) {
            logger.error("Lỗi khi xóa Course ID: {}", id, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
