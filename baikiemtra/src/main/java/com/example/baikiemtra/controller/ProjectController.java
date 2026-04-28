package com.example.baikiemtra.controller;

import com.example.baikiemtra.model.Project;
import com.example.baikiemtra.service.ProjectService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private static final int PAGE_SIZE = 5;
    private static final List<String> ALLOWED_SORT_FIELDS = List.of("projectName", "startDate", "budget");
    private static final List<String> STATUS_OPTIONS = List.of(
            Project.STATUS_NEW,
            Project.STATUS_IN_PROGRESS,
            Project.STATUS_COMPLETED
    );

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @ModelAttribute("statuses")
    public List<String> statuses() {
        return STATUS_OPTIONS;
    }

    @GetMapping
    public String listProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "projectName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword,
            Model model
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                PAGE_SIZE,
                Sort.by(resolveDirection(sortDir), resolveSortField(sortField))
        );
        Page<Project> projectPage = projectService.findProjects(keyword, pageable);

        if (page > 0 && page >= projectPage.getTotalPages() && projectPage.getTotalPages() > 0) {
            return buildListRedirect(projectPage.getTotalPages() - 1, sortField, sortDir, keyword);
        }

        model.addAttribute("projectPage", projectPage);
        model.addAttribute("projects", projectPage.getContent());
        model.addAttribute("currentPage", projectPage.getNumber());
        model.addAttribute("totalPages", projectPage.getTotalPages());
        model.addAttribute("sortField", resolveSortField(sortField));
        model.addAttribute("sortDir", resolveDirection(sortDir).name().toLowerCase());
        model.addAttribute("keyword", keyword);
        model.addAttribute("reverseSortDir", "asc".equalsIgnoreCase(sortDir) ? "desc" : "asc");
        return "projects/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("project", new Project());
        model.addAttribute("formAction", "/projects");
        model.addAttribute("pageTitle", "Thêm dự án");
        model.addAttribute("currentPage", 0);
        model.addAttribute("sortField", "projectName");
        model.addAttribute("sortDir", "asc");
        model.addAttribute("keyword", "");
        return "projects/form";
    }

    @PostMapping
    public String createProject(
            @Valid @ModelAttribute("project") Project project,
            BindingResult bindingResult,
            Model model
    ) {
        validateBusinessRules(project, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/projects");
            model.addAttribute("pageTitle", "Thêm dự án");
            model.addAttribute("currentPage", 0);
            model.addAttribute("sortField", "projectName");
            model.addAttribute("sortDir", "asc");
            model.addAttribute("keyword", "");
            return "projects/form";
        }

        projectService.save(project);
        return "redirect:/projects";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "projectName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword,
            Model model
    ) {
        model.addAttribute("project", projectService.getProject(id));
        model.addAttribute("formAction", "/projects/" + id);
        model.addAttribute("pageTitle", "Cập nhật dự án");
        model.addAttribute("currentPage", Math.max(page, 0));
        model.addAttribute("sortField", resolveSortField(sortField));
        model.addAttribute("sortDir", resolveDirection(sortDir).name().toLowerCase());
        model.addAttribute("keyword", keyword);
        return "projects/form";
    }

    @PostMapping("/{id}")
    public String updateProject(
            @PathVariable Long id,
            @Valid @ModelAttribute("project") Project project,
            BindingResult bindingResult,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "projectName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword,
            Model model
    ) {
        project.setId(id);
        validateBusinessRules(project, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/projects/" + id);
            model.addAttribute("pageTitle", "Cập nhật dự án");
            model.addAttribute("currentPage", Math.max(page, 0));
            model.addAttribute("sortField", resolveSortField(sortField));
            model.addAttribute("sortDir", resolveDirection(sortDir).name().toLowerCase());
            model.addAttribute("keyword", keyword);
            return "projects/form";
        }

        projectService.save(project);
        return buildListRedirect(page, sortField, sortDir, keyword);
    }

    @PostMapping("/{id}/delete")
    public String deleteProject(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "projectName") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword,
            RedirectAttributes redirectAttributes
    ) {
        projectService.delete(id);
        redirectAttributes.addAttribute("page", Math.max(page, 0));
        redirectAttributes.addAttribute("sortField", resolveSortField(sortField));
        redirectAttributes.addAttribute("sortDir", resolveDirection(sortDir).name().toLowerCase());
        redirectAttributes.addAttribute("keyword", keyword);
        return "redirect:/projects";
    }

    private Sort.Direction resolveDirection(String sortDir) {
        return "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
    }

    private String resolveSortField(String sortField) {
        return ALLOWED_SORT_FIELDS.contains(sortField) ? sortField : "projectName";
    }

    private String buildListRedirect(int page, String sortField, String sortDir, String keyword) {
        return "redirect:" + UriComponentsBuilder.fromPath("/projects")
                .queryParam("page", Math.max(page, 0))
                .queryParam("sortField", resolveSortField(sortField))
                .queryParam("sortDir", resolveDirection(sortDir).name().toLowerCase())
                .queryParam("keyword", keyword)
                .build()
                .toUriString();
    }

    private void validateBusinessRules(Project project, BindingResult bindingResult) {
        if (project.getStartDate() != null
                && project.getEndDate() != null
                && project.getEndDate().isBefore(project.getStartDate())) {
            bindingResult.rejectValue("endDate", "project.endDate.invalid",
                    "Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
        }

        if (project.getStatus() != null
                && !project.getStatus().isBlank()
                && !STATUS_OPTIONS.contains(project.getStatus())) {
            bindingResult.rejectValue("status", "project.status.invalid", "Trạng thái không hợp lệ.");
        }
    }
}
