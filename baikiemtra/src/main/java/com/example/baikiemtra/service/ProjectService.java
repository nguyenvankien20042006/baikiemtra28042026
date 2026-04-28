package com.example.baikiemtra.service;

import com.example.baikiemtra.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProjectService {

    Page<Project> findProjects(String keyword, Pageable pageable);

    Project getProject(Long id);

    Project save(Project project);

    void delete(Long id);
}
