package com.demo.webtuyendung.controller.hr;

import com.demo.webtuyendung.entity.*;
import com.demo.webtuyendung.enums.InterviewType;
import com.demo.webtuyendung.enums.RequestStatus;
import com.demo.webtuyendung.enums.Round;
import com.demo.webtuyendung.mapper.CandidateMapper;
import com.demo.webtuyendung.mapper.PostMapper;
import com.demo.webtuyendung.payload.CandidateDto;
import com.demo.webtuyendung.payload.CommentRequestDto;
import com.demo.webtuyendung.payload.PostDto;
import com.demo.webtuyendung.repository.*;
import com.demo.webtuyendung.service.EmailSenderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/hr/post")
public class HrPostController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private EmailSenderService emailSenderService;

    private Integer reqId = 0;
    private Integer postId = 0;

    @Autowired
    private CandidateRepository candidateRepository;

    @GetMapping("/add")
    public String addForm(Model model, @RequestParam Integer reqId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity userEntity = userRepository.findByEmail(username).orElse(null);

        if (userEntity == null) {
            return "redirect:/login";
        }
        this.reqId = reqId;
        RequestEntity request = requestRepository.findById(reqId).get();
        PostDto postDto = new PostDto();
        postDto.setPosition(request.getPosition());
        postDto.setDepartment(request.getDepartment());
        postDto.setLocation(request.getLocation());
        postDto.setContractType(request.getContractType().name());
        postDto.setMonths(request.getMonths());
        postDto.setJobDescription(request.getJobDescription());
        postDto.setStandard(request.getStandard());
        model.addAttribute("postDto", postDto);

        return "hr/post/add";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("postDto") @Valid PostDto postDto,
            BindingResult result,
            Model model) {
        if (result.hasErrors()) {
            return "hr/post/add";
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity userEntity = userRepository.findByEmail(username).orElse(null);

        if (userEntity == null) {
            return "redirect:/login";
        }

        RequestEntity request = requestRepository.findById(this.reqId).get();

        PostEntity post = PostMapper.toEntity(postDto, request);
        post.setCreatedAt(LocalDateTime.now());
        post.setCreatedBy(username);
        post.setUpdatedAt(LocalDateTime.now());
        post.setUpdatedBy(username);
        post.setStatus(1);

        // Lưu bài đăng
        postRepository.save(post);

        // LOGIC TỰ ĐỘNG CHUYỂN TRẠNG THÁI REQUEST
        if (request.getRequestStatus() == RequestStatus.WAITING) {
            request.setRequestStatus(RequestStatus.PROCESSING);
            request.setUpdatedAt(LocalDateTime.now());
            request.setUpdatedBy(username);
            requestRepository.save(request);
        }

        return "redirect:/hr/request/detail/" + this.reqId + "?add=true";
    }

    @GetMapping("/edit/{id}")
    public String edit(Model model, @PathVariable Integer id) {
        PostEntity postEntity = postRepository.findById(id).orElse(null);
        if (postEntity != null) {
            PostDto dto = PostMapper.toDto(postEntity);
            model.addAttribute("postDto", dto);
            return "hr/post/edit";
        }

        return "redirect:/hr/post";
    }

    @PostMapping("/update")
    public String updateRequest(@ModelAttribute("postDto") @Valid PostDto postDto,
            BindingResult result,
            Model model) {
        if (result.hasErrors()) {
            return "hr/post/edit";
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        PostEntity postEntity = postRepository.findById(postDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid request ID"));

        RequestEntity request = postEntity.getRequest();

        PostEntity updatedEntity = PostMapper.toEntity(postDto, request);

        updatedEntity.setId(postEntity.getId());

        updatedEntity.setUpdatedAt(LocalDateTime.now());
        updatedEntity.setUpdatedBy(username);

        postRepository.save(updatedEntity);

        return "redirect:/hr/request/detail/" + request.getId() + "?update=true";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Integer id, Model model) {
        PostEntity postEntity = postRepository.findById(id).orElse(null);
        PostDto postDto = PostMapper.toDto(postEntity);
        model.addAttribute("postDto", postDto);
        List<CandidateEntity> candidates = candidateRepository.findAllByPostId(id);
        List<CandidateDto> candidateDtos = new ArrayList<>();
        int count = 0;

        for (CandidateEntity c : candidates) {
            CandidateDto candidateDto = CandidateMapper.toDto(c);
            candidateDtos.add(candidateDto);
            count++;
        }
        postDto.setNumOfCandidates(count);
        this.postId = id;
        model.addAttribute("postDto", postDto);
        model.addAttribute("candidates", candidateDtos);
        return "hr/post/detail";
    }

    @PostMapping("/createSchedule")
    public String createSchedule(
            @RequestParam Integer candidateIdCreateSchedule,
            @RequestParam String scheduleRound,
            @RequestParam LocalDateTime scheduleDateTime,
            @RequestParam String scheduleType,
            @RequestParam String scheduleLocation,
            @RequestParam String scheduleEmail,
            @RequestParam String scheduleSendTime,
            @RequestParam String scheduleEmailTitle,
            @RequestParam String scheduleEmailContent) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<CandidateEntity> opt = candidateRepository.findById(candidateIdCreateSchedule);
        if (opt.isEmpty()) {
            return "redirect:/hr/post/detail/" + this.postId;
        }

        CandidateEntity candidate = opt.get();

        AppointmentEntity appointmentEntity = new AppointmentEntity();

        appointmentEntity.setCreatedAt(LocalDateTime.now());
        appointmentEntity.setCreatedBy(username);
        appointmentEntity.setUpdatedAt(LocalDateTime.now());
        appointmentEntity.setUpdatedBy(username);

        appointmentEntity.setAppointmentDate(scheduleDateTime);
        appointmentEntity.setCandidate(candidate);
        appointmentEntity.setInterviewType(InterviewType.valueOf(scheduleType));
        appointmentEntity.setLocation(scheduleLocation);
        appointmentEntity.setRound(Round.valueOf(scheduleRound));
        appointmentEntity.setStatus(1);

        appointmentRepository.save(appointmentEntity);

        String[] emailArray = scheduleEmail.split("\\s*,\\s*");

        if (scheduleSendTime.equals("IMMEDIATELY")) {
            this.emailSenderService.sendHtmlEmail(candidate.getEmail(), scheduleEmailTitle, scheduleEmailContent);

            for (String s : emailArray) {
                this.emailSenderService.sendHtmlEmail(s, scheduleEmailTitle, scheduleEmailContent);
            }
        }

        return "redirect:/hr/post/detail/" + this.postId + "?createSchedule=true";
    }

    @PostMapping("/changeSchedule")
    public String changeSchedule(
            @RequestParam Integer candidateIdChangeSchedule,
            @RequestParam Integer appIdChangeSchedule,
            @RequestParam String changeScheduleRound,
            @RequestParam LocalDateTime changeScheduleDateTime,
            @RequestParam String changeScheduleType,
            @RequestParam String changeScheduleLocation,
            @RequestParam String changeScheduleEmail,
            @RequestParam String changeScheduleSendTime,
            @RequestParam String changeScheduleEmailTitle,
            @RequestParam String changeScheduleEmailContent) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<CandidateEntity> opt = candidateRepository.findById(candidateIdChangeSchedule);
        if (opt.isEmpty()) {
            return "redirect:/hr/post/detail/" + this.postId;
        }

        AppointmentEntity appointmentEntity = appointmentRepository.findById(appIdChangeSchedule).get();
        appointmentEntity.setUpdatedAt(LocalDateTime.now());
        appointmentEntity.setUpdatedBy(username);

        appointmentEntity.setAppointmentDate(changeScheduleDateTime);
        appointmentEntity.setInterviewType(InterviewType.valueOf(changeScheduleType));
        appointmentEntity.setLocation(changeScheduleLocation);
        appointmentEntity.setRound(Round.valueOf(changeScheduleRound));

        appointmentRepository.save(appointmentEntity);

        String[] emailArray = changeScheduleEmail.split("\\s*,\\s*");

        if (changeScheduleSendTime.equals("IMMEDIATELY")) {
            for (String s : emailArray) {
                this.emailSenderService.sendHtmlEmail(s, changeScheduleEmailTitle, changeScheduleEmailContent);
            }
        }

        return "redirect:/hr/post/detail/" + this.postId + "?changeSchedule=true";
    }

    @PostMapping("/cancelSchedule")
    public String cancelSchedule(
            @RequestParam Integer candidateIdCancelSchedule,
            @RequestParam Integer appIdCancelSchedule,
            @RequestParam(required = false) String cancelReason,
            @RequestParam String cancelScheduleEmailTitle,
            @RequestParam String cancelScheduleEmailContent) {
        Optional<CandidateEntity> opt = candidateRepository.findById(candidateIdCancelSchedule);
        if (opt.isEmpty()) {
            return "redirect:/hr/post/detail/" + this.postId;
        }

        CandidateEntity candidate = opt.get();

        AppointmentEntity appointmentEntity = appointmentRepository.findById(appIdCancelSchedule).get();

        appointmentEntity.setStatus(0);
        appointmentEntity.setNoteToCancel(cancelReason);
        appointmentRepository.save(appointmentEntity);

        this.emailSenderService.sendHtmlEmail(candidate.getEmail(), cancelScheduleEmailTitle,
                cancelScheduleEmailContent);

        return "redirect:/hr/post/detail/" + this.postId + "?cancelSchedule=true";
    }

    @PostMapping("/sendEmail")
    public String sendEmail(
            @RequestParam Integer sendEmailCandidateId,
            @RequestParam(required = false) MultipartFile[] files,
            @RequestParam String sendEmailTitle,
            @RequestParam String sendEmailEmail,
            @RequestParam String sendEmailContent) {
        Optional<CandidateEntity> opt = candidateRepository.findById(sendEmailCandidateId);
        if (opt.isEmpty()) {
            return "redirect:/hr/post/detail/" + this.postId;
        }

        emailSenderService.sendHtmlEmailWithAttachments(
                sendEmailEmail,
                sendEmailTitle,
                sendEmailContent,
                files);

        return "redirect:/hr/post/detail/" + this.postId + "?sendEmail=true";
    }

    @PostMapping("/sendCandidate")
    public String send(@RequestParam("candidateId") Integer candidateId, @RequestParam("notes") String notes) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity userEntity = userRepository.findByEmail(username).get();
        Optional<EmployeeEntity> employeeOpt = employeeRepository.findByUser(userEntity);
        EmployeeEntity commenter = employeeOpt.get();

        Optional<CandidateEntity> opt = candidateRepository.findById(candidateId);
        if (opt.isEmpty()) {
            return "redirect:/hr/post/detail/" + this.postId;
        }

        CandidateEntity candidate = opt.get();
        candidate.setNotes(notes);
        candidate.setStatus(1);
        candidate.setFullName(opt.get().getFullName());
        candidate.setUpdatedAt(LocalDateTime.now());
        candidate.setUpdatedBy(username);
        candidate = candidateRepository.save(candidate);

        CommentEntity comment = new CommentEntity();
        comment.setCandidate(candidate);
        comment.setReviewer(commenter);
        comment.setContent(notes);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setCreatedBy(commenter.getFullName());
        comment.setUpdatedAt(LocalDateTime.now());
        comment.setUpdatedBy(commenter.getFullName());
        commentRepository.save(comment);

        return "redirect:/hr/post/detail/" + this.postId + "?send=true";
    }

    @PostMapping("/comment")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> comment(@RequestBody CommentRequestDto commentRequest) {
        Optional<CandidateEntity> opt = candidateRepository.findById(commentRequest.getCandidateIdSendComment());
        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Ứng viên không tìm thấy!"));
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity userEntity = userRepository.findByEmail(username).get();
        Optional<EmployeeEntity> employeeOpt = employeeRepository.findByUser(userEntity);
        EmployeeEntity commenter = employeeOpt.get();

        CandidateEntity candidate = opt.get();
        CommentEntity comment = new CommentEntity();
        comment.setCandidate(candidate);
        comment.setReviewer(commenter);
        comment.setContent(commentRequest.getContent());
        comment.setCreatedAt(LocalDateTime.now());
        comment.setCreatedBy(commenter.getFullName());
        comment.setUpdatedAt(LocalDateTime.now());
        comment.setUpdatedBy(commenter.getFullName());
        commentRepository.save(comment);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("reviewerName", commenter.getFullName());
        response.put("content", commentRequest.getContent());
        response.put("createdAt", comment.getCreatedAt().toString());

        return ResponseEntity.ok(response);
    }

}
