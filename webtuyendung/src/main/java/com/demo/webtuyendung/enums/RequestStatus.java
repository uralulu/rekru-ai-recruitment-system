package com.demo.webtuyendung.enums;

public enum RequestStatus {
    PROCESSING("Đang thực hiện"),
    WAITING("Chờ xác nhận"),
    CANCELED("Đã huỷ"),
    COMPLETED("Hoàn thành");

    private String requestStatus;

    RequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public String getStatus() {
        return requestStatus;
    }

    @Override
    public String toString() {
        return this.requestStatus;
    }

    public static String getStatusForUI(CandidateStatus status) {
        return status.getStatus();
    }

}