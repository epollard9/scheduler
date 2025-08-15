package com.example.scheduler.controller;

import com.example.scheduler.Service.EmployeesService;
import com.example.scheduler.Service.ScheduleService;
import com.example.scheduler.model.Employee;
import com.example.scheduler.repo.EmployeeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Controller
@RequiredArgsConstructor
public class ViewSchedulesController {

    private final EmployeesService employeesService;
    private final ScheduleService scheduleService;
    private final EmployeeRepo repo;

    @GetMapping("/initialInfo")
    public String initialInfo(Model model) {
        List<Employee> employees = employeesService.getEmployees();
        model.addAttribute("employees", employees);
        return "scheduleInitialInfo";
    }
    @PostMapping("/processInfo")
    public String initialInfo(@RequestParam String start,
                              @RequestParam String end,
                              @RequestParam int opening_demand,
                              @RequestParam int mid_demand,
                              @RequestParam int closing_demand,
                              @RequestParam int shift_length,
                              @RequestParam String id,
                              Model model) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date startDate = sdf.parse(start);
        Date endDate = sdf.parse(end);
        long difference = endDate.getTime() - startDate.getTime();
        long days = TimeUnit.MILLISECONDS.toDays(difference);
        String[] employeeIds = id.split(",");
        List<Employee> employees = new ArrayList<Employee>();
        for(int i = 0; i < employeeIds.length; i++) {
            Optional<Employee> employee = employeesService.getEmployeeById(Long.parseLong(employeeIds[i]));
            if (employee.isPresent()) {
                Employee selected = employee.get();
                employees.add(selected);
            }
        }
        scheduleService.createSchedule(days, employees, opening_demand, mid_demand, closing_demand, shift_length, startDate);

        return "scheduleInitialInfo";
    }
}
