package com.example.employee_service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class PairService {

    public record CommonProject(int projectId, long daysWorked) {}
    public record PairResult(int empId1, int empId2, long totalDays,
                             List<CommonProject> commonProjects) {}

    public PairResult analyze(MultipartFile file) throws Exception {
        List<WorkRecord> records = parseCsv(file);
        return findBestPair(records);
    }

    private List<WorkRecord> parseCsv(MultipartFile file) throws Exception {
        List<WorkRecord> records = new ArrayList<>();
        LocalDate today = LocalDate.now();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 4) continue;

                int empId = Integer.parseInt(parts[0].trim());
                int projectId = Integer.parseInt(parts[1].trim());
                LocalDate from = DateParser.parse(parts[2]);
                LocalDate toRaw = DateParser.parse(parts[3]);
                LocalDate to = (toRaw == null) ? today : toRaw; // изискване 1) NULL = днес

                records.add(new WorkRecord(empId, projectId, from, to));
            }
        }
        return records;
    }

    public PairResult findBestPair(List<WorkRecord> records) {
         // group by project, since two people can only share days within the same project
        Map<Integer, List<WorkRecord>> byProject = new HashMap<>();
        for (WorkRecord r : records) {
            byProject.computeIfAbsent(r.projectId(), k -> new ArrayList<>()).add(r);
        }

        Map<Long, Map<Integer, Long>> daysPerPairPerProject = new HashMap<>();
        // key = emp1 * 100000 + emp2 (emp1 < emp2)

        for (var entry : byProject.entrySet()) {
            int projectId = entry.getKey();
            List<WorkRecord> list = entry.getValue();

            //inside the project, group the records by employe
            Map<Integer, List<WorkRecord>> byEmp = new HashMap<>();
            for (WorkRecord r : list) {
                byEmp.computeIfAbsent(r.empId(), k -> new ArrayList<>()).add(r);
            }

            List<Integer> emps = new ArrayList<>(byEmp.keySet());
            Collections.sort(emps);

            for (int i = 0; i < emps.size(); i++) {
                for (int j = i + 1; j < emps.size(); j++) {
                    int e1 = emps.get(i), e2 = emps.get(j);
                    long overlap = totalOverlap(byEmp.get(e1), byEmp.get(e2));
                    if (overlap > 0) {
                        long pairKey = pairKey(e1, e2);
                        daysPerPairPerProject
                                .computeIfAbsent(pairKey, k -> new HashMap<>())
                                .merge(projectId, overlap, Long::sum);
                    }
                }
            }
        }

        //pick the pair with the most days across all shared projects
        long bestKey = -1; long bestTotal = -1;
        for (var e : daysPerPairPerProject.entrySet()) {
            long total = e.getValue().values().stream().mapToLong(Long::longValue).sum();
            if (total > bestTotal) { bestTotal = total; bestKey = e.getKey(); }
        }

        if (bestKey == -1) return null;

        int emp1 = (int) (bestKey / 100000);
        int emp2 = (int) (bestKey % 100000);

        List<CommonProject> projects = new ArrayList<>();
        for (var e : daysPerPairPerProject.get(bestKey).entrySet()) {
            projects.add(new CommonProject(e.getKey(), e.getValue()));
        }
        projects.sort(Comparator.comparingInt(CommonProject::projectId));

        return new PairResult(emp1, emp2, bestTotal, projects);
    }

    private long pairKey(int e1, int e2) {
        return (long) Math.min(e1, e2) * 100000 + Math.max(e1, e2);
    }

    //erges each employee's intervals, then sums the days where the two overlap
    private long totalOverlap(List<WorkRecord> a, List<WorkRecord> b) {
        List<WorkRecord> mergedA = merge(a);
        List<WorkRecord> mergedB = merge(b);
        long days = 0;
        for (WorkRecord ra : mergedA) {
            for (WorkRecord rb : mergedB) {
                LocalDate start = ra.dateFrom().isAfter(rb.dateFrom()) ? ra.dateFrom() : rb.dateFrom();
                LocalDate end   = ra.dateTo().isBefore(rb.dateTo())     ? ra.dateTo()   : rb.dateTo();
                if (!end.isBefore(start)) {
                    days += ChronoUnit.DAYS.between(start, end); // +1, ако се брои и последният ден
                }
            }
        }
        return days;
    }

    private List<WorkRecord> merge(List<WorkRecord> intervals) {
        intervals.sort(Comparator.comparing(WorkRecord::dateFrom));
        List<WorkRecord> result = new ArrayList<>();
        for (WorkRecord cur : intervals) {
            if (result.isEmpty() || cur.dateFrom().isAfter(result.get(result.size()-1).dateTo().plusDays(1))) {
                result.add(cur);
            } else {
                WorkRecord last = result.get(result.size()-1);
                if (cur.dateTo().isAfter(last.dateTo())) {
                    result.set(result.size()-1,
                            new WorkRecord(last.empId(), last.projectId(), last.dateFrom(), cur.dateTo()));
                }
            }
        }
        return result;
    }
}