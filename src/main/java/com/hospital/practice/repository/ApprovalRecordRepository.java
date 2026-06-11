package com.hospital.practice.repository;

import com.hospital.practice.entity.ApprovalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalRecordRepository extends JpaRepository<ApprovalRecord, Long> {
    List<ApprovalRecord> findByBusinessIdAndBusinessTypeOrderByApprovalTimeAsc(Long businessId, ApprovalRecord.BusinessType businessType);
}
