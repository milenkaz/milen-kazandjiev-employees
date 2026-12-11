package com.example.employee_service;

import java.time.LocalDate;

public record WorkRecord(int empId, int projectId, LocalDate dateFrom, LocalDate dateTo) {}