package com.example.scheduler.Service;

import com.example.scheduler.model.Employee;
import com.example.scheduler.repo.EmployeeRepo;
import com.google.ortools.Loader;
import com.google.ortools.sat.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import java.util.stream.IntStream;

enum Day {
    Sunday,
    Monday,
    Tuesday,
    Wednesday,
    Thursday,
    Friday,
    Saturday
}


@RequiredArgsConstructor
@Service
public class ScheduleService {
    private final EmployeeRepo employeeRepo;

    public void createSchedule(long numDays,
                               List<Employee> employees,
                               int opening_demand,
                               int mid_demand,
                               int closing_demand,
                               int shift_length,
                               Date start_date) {
        final int numEmployees = employees.size();
        final int days = (int) numDays + 1;
        final int numShifts = 3;
        final int[] allEmployees = IntStream.range(0, numEmployees).toArray();
        final int[] allDays = IntStream.range(0, days).toArray();
        final int[] allShifts = IntStream.range(0, numShifts).toArray();
        final HashMap<Integer, Employee> map = new HashMap<Integer, Employee>();
        CpModel model = new CpModel();
        Loader.loadNativeLibraries();

        Literal[][][] shifts = new Literal[numEmployees][days][numShifts];
        for (int e : allEmployees) {
            map.put(e,  employees.get(e));
            for (int d : allDays) {
                for (int s : allShifts) {
                    shifts[e][d][s] = model.newBoolVar("shifts_n" + e + "d" + d + "s" + s);
                }
            }
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(start_date);
        DateFormat formatter = new SimpleDateFormat("EEEE");

        final int[][][] shiftRequests = new int[numEmployees][days][numShifts];
        for (int e : allEmployees) {
            String preference = employees.get(e).getPreference();
            String[] split = preference.split(",");
            List<Day> dayList = new ArrayList<Day>();
            for(String s: split) {
                dayList.add(Day.valueOf(s));
            }
            for (int d : allDays) {
                calendar.setTime(start_date);
                calendar.add(Calendar.DATE, d);
                String dayOfWeekString = formatter.format(calendar.getTime());
                System.out.println(map.get(e)+ " " + dayOfWeekString);
                if (dayList.contains(Day.valueOf(dayOfWeekString))) {
                    for (int s: allShifts) {
                        shiftRequests[e][d][s] = 1;
                    }
                }

            }
        }
        for (int e : allEmployees) {
            for (int d : allDays) {
                for (int s: allShifts) {
                    System.out.println("E " + map.get(e) + " D " + d + " S " + s + "RESULTS: " + shiftRequests[e][d][s]);
                }
            }
        }
        System.out.println(map);
        //Creates condition that Each shift is assigned to one employee per day
        for (int d: allDays) {
            for (int s: allShifts) {
                List<Literal> employeesL = new ArrayList<>();
                for (int e: allEmployees) {
                    employeesL.add(shifts[e][d][s]);
                }
                model.addExactlyOne(employeesL);
            }
        }

        //Creates condition that Each employee works at most one shift per day
        for (int e: allEmployees) {
            for (int d: allDays) {
                List<Literal> work = new ArrayList<>();
                for (int s: allShifts) {
                    work.add(shifts[e][d][s]);
                }
                model.addAtMostOne(work);
            }
        }

        //Creates condition to try and evenly distribute the shifts
        int minShiftsPerEmployee = (numShifts * days) / numEmployees;
        int maxShiftsPerEmployee;
        if ((numShifts * days) % numEmployees == 0) {
            maxShiftsPerEmployee = minShiftsPerEmployee;
        } else {
            maxShiftsPerEmployee = minShiftsPerEmployee + 1;
        }
        for (int e: allEmployees) {
            LinearExprBuilder shiftsWorked = LinearExpr.newBuilder();
            for (int d: allDays) {
                for (int s: allShifts) {
                    shiftsWorked.add(shifts[e][d][s]);
                }
            }
            model.addLinearConstraint(shiftsWorked, minShiftsPerEmployee, maxShiftsPerEmployee);
        }
        // Tries to maximize shift requests:
        LinearExprBuilder obj = LinearExpr.newBuilder();
        for (int e: allEmployees) {
            for (int d: allDays) {
                for (int s: allShifts) {
                    obj.addTerm(shifts[e][d][s], shiftRequests[e][d][s]);
                }
            }
        }
        model.maximize(obj);
        // Solver
        CpSolver solver = new CpSolver();
        solver.getParameters().setLinearizationLevel(0);
        solver.getParameters().setEnumerateAllSolutions(true);

        final int solutionLimit = 1;
        class VarArraySolutionPrinterWithLimit extends CpSolverSolutionCallback {
            public VarArraySolutionPrinterWithLimit(
                    int[] allEmployees, int[] allDays, int[] allShifts, Literal[][][] shifts, int limit) {
                solutionCount = 0;
                this.allEmployees = allEmployees;
                this.allDays = allDays;
                this.allShifts = allShifts;
                this.shifts = shifts;
                solutionLimit = limit;
            }

            @Override
            public void onSolutionCallback() {
                solutionCount++;
                if (solutionCount >= solutionLimit) {
                    System.out.printf("Stop search after %d solutions%n", solutionLimit);
                    stopSearch();
                }
            }

            public int getSolutionCount() {
                return solutionCount;
            }

            private int solutionCount;
            private final int[] allEmployees;
            private final int[] allDays;
            private final int[] allShifts;
            private final Literal[][][] shifts;
            private final int solutionLimit;
        }

        VarArraySolutionPrinterWithLimit cb =
                new VarArraySolutionPrinterWithLimit(allEmployees, allDays, allShifts, shifts, solutionLimit);

        CpSolverStatus status = solver.solve(model, cb);
        if (status == CpSolverStatus.OPTIMAL || status == CpSolverStatus.FEASIBLE) {
            System.out.printf("Solution:%n");
            for (int d : allDays) {
                calendar.setTime(start_date);
                calendar.add(Calendar.DATE, d);
                String dayOfWeekString = formatter.format(calendar.getTime());
                System.out.println(dayOfWeekString);
                for (int e : allEmployees) {
                    for (int s : allShifts) {
                        if (solver.booleanValue(shifts[e][d][s])) {
                            if (shiftRequests[e][d][s] == 1) {
                                System.out.println("  " + map.get(e) + " Works  shift (requested) " + s);
                            } else {
                                System.out.println("  " + map.get(e) + " Works  shift (not requested) " + s);
                            }
                        }
                    }
                }
            }
            System.out.printf("Number of shift requests met = %f (out of %d)%n", solver.objectiveValue(),
                    numEmployees * minShiftsPerEmployee);
        } else {
            System.out.println("No optimal solution found !");
        }
        // Statistics.
        System.out.println("Statistics");
        System.out.printf("  conflicts: %d%n", solver.numConflicts());
        System.out.printf("  branches : %d%n", solver.numBranches());
        System.out.printf("  wall time: %f s%n", solver.wallTime());

    }
}


