package com.demo.webtuyendung.repository;

import com.demo.webtuyendung.entity.RequestEntity;
import com.demo.webtuyendung.enums.RequestStatus;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@SpringBootApplication
public interface RequestRepository extends JpaRepository<RequestEntity, Integer> {
    long countByRequestStatus(RequestStatus status);

    long countByDepartment(String department);
    long countByDepartmentAndRequestStatus(String department, RequestStatus status);


}

