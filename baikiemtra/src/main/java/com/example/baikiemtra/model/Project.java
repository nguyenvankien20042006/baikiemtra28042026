package com.example.baikiemtra.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
@Table(name = "projects")
public class Project {

    public static final String STATUS_NEW = "Mới";
    public static final String STATUS_IN_PROGRESS = "Đang thực hiện";
    public static final String STATUS_COMPLETED = "Hoàn thành";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên dự án là bắt buộc.")
    @Size(min = 5, max = 100, message = "Tên dự án phải từ 5 đến 100 ký tự.")
    @Column(nullable = false, length = 100)
    private String projectName;

    @NotBlank(message = "Khách hàng là bắt buộc.")
    @Size(min = 2, max = 100, message = "Khách hàng phải từ 2 đến 100 ký tự.")
    @Column(nullable = false, length = 100)
    private String client;

    @NotNull(message = "Ngày bắt đầu là bắt buộc.")
    @PastOrPresent(message = "Ngày bắt đầu chỉ được là ngày trong quá khứ hoặc hiện tại.")
    @Column(nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Ngày kết thúc là bắt buộc.")
    @Column(nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Ngân sách là bắt buộc.")
    @DecimalMin(value = "10000000.0", message = "Ngân sách phải từ 10.000.000 VNĐ.")
    @DecimalMax(value = "1000000000.0", message = "Ngân sách không vượt quá 1.000.000.000 VNĐ.")
    @Column(nullable = false)
    private Double budget;

    @NotBlank(message = "Trạng thái là bắt buộc.")
    @Column(nullable = false, length = 30)
    private String status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Double getBudget() {
        return budget;
    }

    public void setBudget(Double budget) {
        this.budget = budget;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
