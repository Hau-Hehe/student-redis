package com.example.student_service.service;

import com.example.student_service.entity.Student;
import com.example.student_service.repository.StudentRepo;
import jakarta.ws.rs.Path;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepo studentRepo;

    @Cacheable(value = "students_list")
    public List<Student> getAllStudents() {
        log.info("Fetching all students from data");
        return studentRepo.findAll();
    }

    @Cacheable(value = "students", key = "#id")
    public Student getStudentById(Long id) {
        log.info("Fetching student by id {}", id);
        return studentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("No student is found by id: " + id));
    }

    @CacheEvict(value = "students_list", allEntries = true)
    public Student createStudent(Student student) {
        log.info("Creating new student");
        return studentRepo.save(student);
    }

    @Caching(
            put = {@CachePut(value = "students", key = "#id")},
            evict = {@CacheEvict(value = "students_list", allEntries = true)}
    )
    public Student updateStudent(Long id, Student student) {
        log.info("Update student by id: {}", id);
        Student existingStudent = studentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("NO student is found by id: " + id));
        existingStudent.setFullName(student.getFullName());
        existingStudent.setEmail(student.getEmail());
        existingStudent.setMajor(student.getMajor());

        return studentRepo.save(existingStudent);
    }

    @Caching(evict = {
            @CacheEvict(value = "students", key = "#id"),
            @CacheEvict(value = "students_list", allEntries = true)
    })
    public void deleteStudent(Long id) {
        log.info("Deleting student id {}", id);
        if(!studentRepo.existsById(id)) {
            throw new RuntimeException("No student is found by id: " + id);
        }
        studentRepo.deleteById(id);
    }
}
