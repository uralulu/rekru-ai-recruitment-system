package com.demo.webtuyendung.controller;


import com.demo.webtuyendung.entity.EmployeeEntity;
import com.demo.webtuyendung.entity.UserEntity;
import com.demo.webtuyendung.mapper.CandidateMapper;
import com.demo.webtuyendung.mapper.CommentMapper;
import com.demo.webtuyendung.mapper.EmployeeMapper;
import com.demo.webtuyendung.payload.CandidateDto;
import com.demo.webtuyendung.payload.CommentDto;
import com.demo.webtuyendung.payload.EmployeeDto;
import com.demo.webtuyendung.repository.*;
import com.demo.webtuyendung.service.GitHubUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private GitHubUploadService uploadService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PostRepository postRepository;

    @GetMapping("/candidate/{id}")
    public CandidateDto candidateDto(@PathVariable Integer id) {
        CandidateDto candidateDto = CandidateMapper.toDtoVietnamese(candidateRepository.findById(id).get());

        List<CommentDto> commentDtos = commentRepository.findAllByCandidateId(id).stream()
                .map(CommentMapper::toDto)
                .collect(Collectors.toList());

        candidateDto.setCommentDtos(commentDtos);

        return candidateDto;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("upload") MultipartFile file) {
        String filePath = "uploadCke/" + file.getOriginalFilename();
        String url = uploadService.uploadFile(file, filePath);
        Map<String, Object> response = new HashMap<>();
        response.put("url", url);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/posts-by-month")
    public ResponseEntity<int[]> getPostsByMonth(@RequestParam int year) {
        List<Object[]> postsByMonth = postRepository.countPostsByMonth(year);

        int[] postCounts = new int[12];
        for (Object[] row : postsByMonth) {
            int month = (int) row[0] - 1;
            long count = (long) row[1];
            postCounts[month] = (int) count;
        }

        return ResponseEntity.ok(postCounts);
    }

    @GetMapping("/department/posts-by-month")
    public ResponseEntity<int[]> department(@RequestParam int year) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity userEntity = userRepository.findByEmail(username).orElse(null);
        Optional<EmployeeEntity> employeeOpt = employeeRepository.findByUser(userEntity);

        EmployeeEntity employee = employeeOpt.get();
        String department = employee.getDepartment();

        List<Object[]> postsByMonth = postRepository.countPostsDepartmentByMonth(year, department);

        int[] postCounts = new int[12];
        for (Object[] row : postsByMonth) {
            int month = (int) row[0] - 1;
            long count = (long) row[1];
            postCounts[month] = (int) count;
        }

        return ResponseEntity.ok(postCounts);
    }


}