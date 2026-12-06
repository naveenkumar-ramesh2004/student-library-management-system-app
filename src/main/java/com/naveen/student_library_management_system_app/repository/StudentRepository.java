package com.naveen.student_library_management_system_app.repository;

import com.naveen.student_library_management_system_app.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student,Integer> {
}
