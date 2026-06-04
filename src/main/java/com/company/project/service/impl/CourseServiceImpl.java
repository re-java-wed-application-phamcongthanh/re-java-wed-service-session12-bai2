package com.company.project.service.impl;

import com.company.project.model.Course;
import com.company.project.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CourseServiceImpl implements CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseServiceImpl.class);
    private final List<Course> courses = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public List<Course> getAllCourses() {
        return new ArrayList<>(courses);
    }

    @Override
    public Course getCourseById(Long id) {
        Optional<Course> courseOpt = courses.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (courseOpt.isEmpty()) {
            logger.warn("Không tìm thấy Course theo ID: {}", id);
            return null;
        }
        return courseOpt.get();
    }

    @Override
    public Course createCourse(Course course) {
        course.setId(idGenerator.getAndIncrement());
        courses.add(course);
        logger.info("Tạo mới Course thành công: {}", course.getCourseName());
        return course;
    }

    @Override
    public Course updateCourse(Long id, Course updatedCourse) {
        Optional<Course> courseOpt = courses.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (courseOpt.isEmpty()) {
            logger.warn("Không tìm thấy Course theo ID: {} để cập nhật", id);
            return null;
        }

        Course existingCourse = courseOpt.get();
        existingCourse.setCourseName(updatedCourse.getCourseName());
        existingCourse.setInstructor(updatedCourse.getInstructor());
        existingCourse.setDurationHours(updatedCourse.getDurationHours());
        existingCourse.setFee(updatedCourse.getFee());
        
        logger.info("Cập nhật Course thành công: {}", existingCourse.getCourseName());
        return existingCourse;
    }

    @Override
    public void deleteCourse(Long id) {
        boolean removed = courses.removeIf(c -> c.getId().equals(id));
        if (!removed) {
            logger.warn("Không tìm thấy Course theo ID: {} để xóa", id);
        }
    }
}
