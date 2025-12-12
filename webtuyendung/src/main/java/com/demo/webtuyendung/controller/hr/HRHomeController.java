package com.demo.webtuyendung.controller.hr;


import com.demo.webtuyendung.entity.AppointmentEntity;
import com.demo.webtuyendung.enums.RequestStatus;
import com.demo.webtuyendung.repository.AppointmentRepository;
import com.demo.webtuyendung.repository.CandidateRepository;
import com.demo.webtuyendung.repository.PostRepository;
import com.demo.webtuyendung.repository.RequestRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/hr")
public class HRHomeController {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private RequestRepository requestRepository;
    @GetMapping("/dashboard")
    public String employee(Model model) {
        model.addAttribute("countAppointment", appointmentRepository.count());
        model.addAttribute("countCandidate", candidateRepository.count());
        model.addAttribute("countPost", postRepository.count());
        model.addAttribute("countRequest", requestRepository.count());

        long countProcessing = requestRepository.countByRequestStatus(RequestStatus.PROCESSING);
        long countWaiting = requestRepository.countByRequestStatus(RequestStatus.WAITING);
        long countCanceled = requestRepository.countByRequestStatus(RequestStatus.CANCELED);
        long countCompleted = requestRepository.countByRequestStatus(RequestStatus.COMPLETED);

        model.addAttribute("countProcessing", countProcessing);
        model.addAttribute("countWaiting", countWaiting);
        model.addAttribute("countCanceled", countCanceled);
        model.addAttribute("countCompleted", countCompleted);

        int year = LocalDate.now().getYear();
        List<Object[]> postsByMonth = postRepository.countPostsByMonth(year);

        int[] postCounts = new int[12];
        for (Object[] row : postsByMonth) {
            int month = (int) row[0] - 1;
            long count = (long) row[1];
            postCounts[month] = (int) count;
        }

        model.addAttribute("postCounts", postCounts);

        List<AppointmentEntity> latestAppointments = appointmentRepository.findTop5ByOrderByAppointmentDateDesc();
        model.addAttribute("latestAppointments", latestAppointments);

        LocalDateTime currentDateTime = LocalDateTime.now();
        long futureAppointmentsCount = appointmentRepository.countByAppointmentDateAfter(currentDateTime);
        model.addAttribute("futureAppointmentsCount", futureAppointmentsCount);

        return "hr/dashboard";
    }
}