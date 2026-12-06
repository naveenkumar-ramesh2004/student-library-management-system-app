package com.naveen.student_library_management_system_app.repository;

import com.naveen.student_library_management_system_app.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book,Integer> {
}
