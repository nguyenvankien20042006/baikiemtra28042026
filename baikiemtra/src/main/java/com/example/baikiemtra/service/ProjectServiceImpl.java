package com.example.baikiemtra.service;

import com.example.baikiemtra.model.Project;
import com.example.baikiemtra.repository.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public Page<Project> findProjects(String keyword, Pageable pageable) {
        if (!StringUtils.hasText(keyword)) {
            return projectRepository.findAll(pageable);
        }
        String normalizedKeyword = keyword.trim();
        return projectRepository.findByProjectNameContainingIgnoreCaseOrClientContainingIgnoreCase(
                normalizedKeyword,
                normalizedKeyword,
                pageable
        );
    }

    @Override
    public Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dự án với id: " + id));
    }

    @Override
    public Project save(Project project) {
        return projectRepository.save(project);
    }

    @Override
    public void delete(Long id) {
        projectRepository.deleteById(id);
    }
}
