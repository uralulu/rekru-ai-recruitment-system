package com.demo.webtuyendung.controller.dep;


import com.demo.webtuyendung.entity.AppointmentEntity;
import com.demo.webtuyendung.entity.EmployeeEntity;
import com.demo.webtuyendung.entity.UserEntity;
import com.demo.webtuyendung.enums.RequestStatus;
import com.demo.webtuyendung.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/dep")
public class DepHomeController {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;


    @GetMapping("/dashboard")
    public String employee(Model model) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity userEntity = userRepository.findByEmail(username).orElse(null);

        if (userEntity == null) {
            return "redirect:/login";
        }

        Optional<EmployeeEntity> employeeOpt = employeeRepository.findByUser(userEntity);
        if (employeeOpt.isEmpty()) {
            return "redirect:/login";
        }

        EmployeeEntity employee = employeeOpt.get();
        String department = employee.getDepartment();

        model.addAttribute("countAppointment", appointmentRepository.countByDepartment(department));
        model.addAttribute("countCandidate", candidateRepository.countByDepartment(department));
        model.addAttribute("countPost", postRepository.countByDepartment(department));
        model.addAttribute("countRequest", requestRepository.countByDepartment(department));


        long countProcessing = requestRepository.countByDepartmentAndRequestStatus(department, RequestStatus.PROCESSING);
        long countWaiting = requestRepository.countByDepartmentAndRequestStatus(department, RequestStatus.WAITING);
        long countCanceled = requestRepository.countByDepartmentAndRequestStatus(department, RequestStatus.CANCELED);
        long countCompleted = requestRepository.countByDepartmentAndRequestStatus(department, RequestStatus.COMPLETED);


        model.addAttribute("department", department);
        model.addAttribute("countProcessing", countProcessing);
        model.addAttribute("countWaiting", countWaiting);
        model.addAttribute("countCanceled", countCanceled);
        model.addAttribute("countCompleted", countCompleted);

        int year = LocalDate.now().getYear();
        List<Object[]> postsByMonth = postRepository.countPostsDepartmentByMonth(year, department);

        int[] postCounts = new int[12];
        for (Object[] row : postsByMonth) {
            int month = (int) row[0] - 1;
            long count = (long) row[1];
            postCounts[month] = (int) count;
        }

        model.addAttribute("postCounts", postCounts);


        List<AppointmentEntity> latestAppointments = appointmentRepository.findTop5ByDepartmentOrderByAppointmentDateDesc(department);
        model.addAttribute("latestAppointments", latestAppointments);

        LocalDateTime currentDateTime = LocalDateTime.now();
        long futureAppointmentsCount = appointmentRepository.countByDepartmentAndAppointmentDateAfter(department, currentDateTime);
        model.addAttribute("futureAppointmentsCount", futureAppointmentsCount);

        return "dep/dashboard";
    }


}