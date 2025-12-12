package com.demo.webtuyendung.payload;

import com.demo.webtuyendung.entity.AbstractEntity;
import com.demo.webtuyendung.enums.CandidateStatus;
import com.demo.webtuyendung.enums.Round;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CandidateDto {
    private Integer id;
    private String fullName;
    private String phoneNumber;
    private String email;
    private String source;
    private String cvFileUrl;
    private String cvFile;
    private String introducer;
    private String description;
    private String position;
    private Integer status;
    private String round;
    private Integer postId;
    private String cVEvaluationStatus;
    private String candidateStatus;
    private LocalDateTime updatedAt;
    private List<CommentDto> commentDtos;
    private Boolean hasAppointment;

    private LocalDateTime nearestAppointmentDate;
    private Integer nearestAppointmentId;
    private String nearestAppointmentLocation;
    private String nearestAppointmentRound;
    private String nearestInterviewType;

    public String getNearestInterviewType() {
        return nearestInterviewType;
    }

    public Integer getNearestAppointmentId() {
        return nearestAppointmentId;
    }

    public void setNearestAppointmentId(Integer nearestAppointmentId) {
        this.nearestAppointmentId = nearestAppointmentId;
    }

    public void setNearestInterviewType(String nearestInterviewType) {
        this.nearestInterviewType = nearestInterviewType;
    }

    public Boolean getHasAppointment() {
        return hasAppointment;
    }

    public void setHasAppointment(Boolean hasAppointment) {
        this.hasAppointment = hasAppointment;
    }

    public LocalDateTime getNearestAppointmentDate() {
        return nearestAppointmentDate;
    }

    public void setNearestAppointmentDate(LocalDateTime nearestAppointmentDate) {
        this.nearestAppointmentDate = nearestAppointmentDate;
    }

    public String getNearestAppointmentLocation() {
        return nearestAppointmentLocation;
    }

    public void setNearestAppointmentLocation(String nearestAppointmentLocation) {
        this.nearestAppointmentLocation = nearestAppointmentLocation;
    }

    public String getNearestAppointmentRound() {
        return nearestAppointmentRound;
    }

    public void setNearestAppointmentRound(String nearestAppointmentRound) {
        this.nearestAppointmentRound = nearestAppointmentRound;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getCvFile() {
        return cvFile;
    }

    public void setCvFile(String cvFile) {
        this.cvFile = cvFile;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCvFileUrl() {
        return cvFileUrl;
    }

    public void setCvFileUrl(String cvFileUrl) {
        this.cvFileUrl = cvFileUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRound() {
        return round;
    }

    public void setRound(String round) {
        this.round = round;
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public String getcVEvaluationStatus() {
        return cVEvaluationStatus;
    }

    public void setcVEvaluationStatus(String cVEvaluationStatus) {
        this.cVEvaluationStatus = cVEvaluationStatus;
    }

    public String getCandidateStatus() {
        return candidateStatus;
    }

    public void setCandidateStatus(String candidateStatus) {
        this.candidateStatus = candidateStatus;
    }

    public String getIntroducer() {
        return introducer;
    }

    public void setIntroducer(String introducer) {
        this.introducer = introducer;
    }

    public List<CommentDto> getCommentDtos() {
        return commentDtos;
    }

    public void setCommentDtos(List<CommentDto> commentDtos) {
        this.commentDtos = commentDtos;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }
    public String getRoundLabel() {
        return Round.getLabel(this.round);
    }
    
    public String getCandidateStatusLabel() {
        return CandidateStatus.getLabel(this.candidateStatus);
    }
    

}
