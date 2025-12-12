package com.demo.webtuyendung.controller;

import com.demo.webtuyendung.entity.CandidateEntity;
import com.demo.webtuyendung.entity.PostEntity;
import com.demo.webtuyendung.enums.CVEvaluationStatus;
import com.demo.webtuyendung.enums.CandidateStatus;
import com.demo.webtuyendung.enums.Round;
import com.demo.webtuyendung.payload.CVAnalysisResultDto;
import com.demo.webtuyendung.repository.CandidateRepository;
import com.demo.webtuyendung.repository.PostRepository;
import com.demo.webtuyendung.service.FileProcessingService;
import com.demo.webtuyendung.service.GitHubUploadService;
import com.demo.webtuyendung.service.GrokAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/hr/cv-test")
@RequiredArgsConstructor
@Slf4j
public class CVScreeningTestController {

    @Autowired
    private GrokAIService grokAIService;

    @Autowired
    private FileProcessingService fileProcessingService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private GitHubUploadService pdfService;


    private final Map<String, byte[]> tempFileStorage = new HashMap<>();

    private Integer postId = 0;

    @GetMapping("/{id}")
    public String testPage(@PathVariable Integer id) {
        this.postId = id;
        return "hr/cv-screening-test";
    }


    @PostMapping("/save")
    @ResponseBody
    public ResponseEntity<String> storeFeedback(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("score") Integer score,
            @RequestParam("summary") String summary,
            @RequestParam("strength") String strength,
            @RequestParam("feedback") String feedback,
            @RequestParam("fileId") String fileId
    ) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        CandidateEntity candidate = new CandidateEntity();
        candidate.setFullName(name);
        candidate.setEmail(email);
        candidate.setPhoneNumber(phone);
        candidate.setScore(score);
        candidate.setSummary(summary);
        candidate.setStrength(strength);
        candidate.setFeedback(feedback);
        candidate.setCreatedAt(LocalDateTime.now());
        candidate.setUpdatedAt(LocalDateTime.now());
        candidate.setCreatedBy(username);
        candidate.setUpdatedBy(username);
        candidate.setStatus(0);
        candidate.setCVEvaluationStatus(CVEvaluationStatus.IN_PROGRESS);
        candidate.setCandidateStatus(CandidateStatus.IN_REVIEW);
        candidate.setRound(Round.PRESCREEN);
        candidate.setSource("TopCV");

        PostEntity postEntity = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("Not Found"));
        candidate.setPost(postEntity);

        System.out.println("CURRENT File ID: " + fileId);

        for (Map.Entry<String, byte[]> entry : tempFileStorage.entrySet()) {
            System.out.println("File ID: " + entry.getKey() + ", File Size: " + entry.getValue().length + " bytes");
        }


        byte[] fileBytes = tempFileStorage.get(fileId);

        String filePathOnRepo = "cv/uploadedFile_" + Instant.now().getEpochSecond() % 1000000 + ".pdf";
        String fileUrl = pdfService.uploadFileFromBytes(fileBytes, "uploadedFile.pdf", filePathOnRepo);
        candidate.setCvFile(fileUrl);
        candidateRepository.save(candidate);

        return ResponseEntity.ok("Ứng viên lưu thành công!");

    }


    @PostMapping("/api/upload")
    @ResponseBody
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "File trống"));
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Chỉ chấp nhận file PDF"));
            }

            String fileId = UUID.randomUUID().toString();

            tempFileStorage.put(fileId, file.getBytes());

            return ResponseEntity.ok(Map.of(
                    "fileId", fileId,
                    "fileName", file.getOriginalFilename(),
                    "size", file.getSize()
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    Map.of("error", "Lỗi upload: " + e.getMessage()));
        }
    }

    @PostMapping("/api/analyze")
    @ResponseBody
    public ResponseEntity<?> analyzeCV(@RequestBody Map<String, Object> request) {
        try {

            String criteria = (String) request.get("criteria");
            List<String> fileIds = (List<String>) request.get("fileIds");

            if (criteria == null || criteria.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Thiếu tiêu chí tuyển dụng"));
            }

            if (fileIds == null || fileIds.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Chưa có file CV nào"));
            }

            List<CVAnalysisResultDto> results = new ArrayList<>();

            for (String fileId : fileIds) {

                byte[] fileBytes = tempFileStorage.get(fileId);
                if (fileBytes == null) {
                    continue;
                }

                try {
                    String cvText = fileProcessingService.extractText(fileBytes, "file.pdf");

                    CVAnalysisResultDto result = grokAIService.analyze(criteria, cvText);
                    results.add(result);

                } catch (Exception e) {

                    CVAnalysisResultDto errorResult = new CVAnalysisResultDto();
                    errorResult.setScore(0);
                    errorResult.setName("Lỗi phân tích");
                    errorResult.setEmail("N/A");
                    errorResult.setPhone("N/A");
                    errorResult.setSummary("Không thể phân tích CV: " + e.getMessage());
                    errorResult.setStrengths(Collections.emptyList());
                    errorResult.setWeaknesses(Collections.singletonList("Lỗi: " + e.getMessage()));

                    results.add(errorResult);
                }
            }


            return ResponseEntity.ok(Map.of("results", results));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    Map.of("error", "Lỗi phân tích: " + e.getMessage()));
        }
    }

    @DeleteMapping("/api/clear")
    @ResponseBody
    public ResponseEntity<?> clearTempFiles() {
        int count = tempFileStorage.size();
        tempFileStorage.clear();
        return ResponseEntity.ok(Map.of("message", "Đã xóa " + count + " files tạm"));
    }
}