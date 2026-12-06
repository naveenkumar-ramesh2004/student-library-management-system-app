package com.naveen.student_library_management_system_app.repository;

import com.naveen.student_library_management_system_app.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card,Integer> {
}
