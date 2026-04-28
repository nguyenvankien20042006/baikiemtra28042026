package com.example.baikiemtra.repository;

import com.example.baikiemtra.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Page<Project> findByProjectNameContainingIgnoreCaseOrClientContainingIgnoreCase(
            String projectNameKeyword,
            String clientKeyword,
            Pageable pageable
    );
}
