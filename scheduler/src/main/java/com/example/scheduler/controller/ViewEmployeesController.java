package com.example.scheduler.controller;

import com.example.scheduler.Service.EmployeesService;
import com.example.scheduler.model.Employee;
import com.example.scheduler.repo.EmployeeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class ViewEmployeesController {

    private final EmployeesService employeesService;
    private final EmployeeRepo repo;

    @GetMapping("/viewEmployees")
    public String viewEmployees(Model model) {
        model.addAttribute("title", "Users!");
        List<Employee> employees = employeesService.getEmployees();
        model.addAttribute("employees", employees);
        return "viewEmployees";
    }

    @GetMapping("/addEmployee")
    public String addEmployee() {
        return "addEmployee";
    }

    @PostMapping("/addEmployeeFunction")
    public String HandleAddEmployee(@RequestParam String name,
                                    @RequestParam String email,
                                    @RequestParam String wage,
                                    @RequestParam int hours,
                                    @RequestParam String preference,
                                    @RequestParam(required = false) String off, Model model) {
        if (off == null) {
            off = "";
        }
        Employee newEmployee = new Employee(name=name, email=email, wage=wage, hours=hours, preference=preference, off=off);
        repo.save(newEmployee);
        return "returnOrAdd";
    }

    @GetMapping("/removeEmployee")
    public String removeEmployee(){
        return "removeEmployee";
    }

    @GetMapping("/search")
    public String searchEmployees(@RequestParam String name, Model model) {
        List<Employee> employees = employeesService.getEmployeesByName(name);
        model.addAttribute("name", name);
        model.addAttribute("employees", employees);
        return "search";
    }

    @PostMapping("/viewEmployee")
    public String HandleSelectEmployee(@RequestParam String id, Model model){
        long convertedId = Long.parseLong(id);
        Optional<Employee> selectedEmployee = employeesService.getEmployeeById(convertedId);
        if (selectedEmployee.isPresent()) {
         Employee employee = selectedEmployee.get();
         model.addAttribute("employee", employee);
         return "viewEmployee";
        } else {
            return "index";
        }
    }

    @PostMapping("/deleteEmployee")
    public String deleteEmployee(@RequestParam String id) {
        long convertedId = Long.parseLong(id);
        Optional<Employee> selectedEmployee = employeesService.getEmployeeById(convertedId);
        if (selectedEmployee.isPresent()) {
            Employee employee = selectedEmployee.get();
            repo.delete(employee);
            return "returnOrDelete";
        }
        else{
            return "index";
        }
    }

    @PostMapping("/editEmployee")
    public String editEmployee(@RequestParam String id, Model model) {
        long convertedId = Long.parseLong(id);
        Optional<Employee> selectedEmployee = employeesService.getEmployeeById(convertedId);
        if (selectedEmployee.isPresent()) {
            Employee employee = selectedEmployee.get();
            model.addAttribute("employee", employee);
            return "editEmployee";
        } else {
            return "index";
        }
    }

    @PostMapping("/editInformation")
    public String updateInformation(@RequestParam String id,
                                    @RequestParam String name,
                                    @RequestParam String email,
                                    @RequestParam String wage,
                                    @RequestParam int hours,
                                    @RequestParam String preference,
                                    @RequestParam String off, Model model) {
        long convertedId = Long.parseLong(id);
        Optional<Employee> selectedEmployee = employeesService.getEmployeeById(convertedId);
        if (selectedEmployee.isPresent()) {
            Employee employee = selectedEmployee.get();
            employee.setName(name);
            employee.setEmail(email);
            employee.setWage(wage);
            employee.setHours(hours);
            employee.setPreference(preference);
            employee.setOff(off);
            repo.save(employee);
            model.addAttribute("employee", employee);
        }
        return "viewEmployee";
    }
}
