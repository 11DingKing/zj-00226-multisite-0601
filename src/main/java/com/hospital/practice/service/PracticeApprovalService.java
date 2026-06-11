package com.hospital.practice.service;

import com.hospital.practice.dto.*;
import com.hospital.practice.entity.*;
import com.hospital.practice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PracticeApprovalService {

    private final DoctorRepository doctorRepository;
    private final MultiSiteRegistrationRepository multiSiteRegistrationRepository;
    private final ConsultationApplicationRepository consultationApplicationRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final ScheduleRepository scheduleRepository;
    private final ViolationRepository violationRepository;

    @Value("${app.monthly-consult-limit}")
    private int monthlyConsultLimit;

    @Transactional
    public MultiSiteRegistration submitMultiSiteRegistration(MultiSiteRegistrationRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));

        ConflictCheckResult conflict = checkConflicts(doctor, request.getStartTime(), request.getEndTime());
        if (conflict.isHasConflict()) {
            throw new RuntimeException("时段冲突，无法提交: " + String.join("; ", conflict.getConflictDetails()));
        }

        MultiSiteRegistration registration = MultiSiteRegistration.builder()
                .doctor(doctor)
                .targetInstitution(request.getTargetInstitution())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .purpose(request.getPurpose())
                .status(MultiSiteRegistration.RegistrationStatus.PENDING)
                .build();

        return multiSiteRegistrationRepository.save(registration);
    }

    @Transactional
    public ConsultationApplication submitConsultationApplication(ConsultationApplicationRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));

        ConflictCheckResult conflict = checkConflicts(doctor, request.getStartTime(), request.getEndTime());
        if (conflict.isHasConflict()) {
            throw new RuntimeException("时段冲突，无法提交: " + String.join("; ", conflict.getConflictDetails()));
        }

        if (conflict.isFrequencyWarning()) {
            throw new RuntimeException(conflict.getFrequencyWarningMessage());
        }

        ConsultationApplication application = ConsultationApplication.builder()
                .doctor(doctor)
                .targetInstitution(request.getTargetInstitution())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .purpose(request.getPurpose())
                .status(ConsultationApplication.ApplicationStatus.PENDING)
                .build();

        return consultationApplicationRepository.save(application);
    }

    public ConflictCheckResult checkConflicts(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime) {
        List<String> details = new ArrayList<>();
        boolean hasConflict = false;

        List<Schedule> scheduleConflicts = scheduleRepository.findOverlapping(doctor, startTime, endTime);
        if (!scheduleConflicts.isEmpty()) {
            hasConflict = true;
            details.add("申请时段与本院排班冲突(" + scheduleConflicts.size() + "条排班)");
        }

        List<MultiSiteRegistration.RegistrationStatus> activeStatuses = List.of(
                MultiSiteRegistration.RegistrationStatus.PENDING,
                MultiSiteRegistration.RegistrationStatus.DEPT_APPROVED,
                MultiSiteRegistration.RegistrationStatus.MED_APPROVED,
                MultiSiteRegistration.RegistrationStatus.LEADER_APPROVED
        );
        List<MultiSiteRegistration> multiSiteConflicts =
                multiSiteRegistrationRepository.findOverlapping(doctor, activeStatuses, startTime, endTime);
        if (!multiSiteConflicts.isEmpty()) {
            hasConflict = true;
            details.add("申请时段与已有多点执业备案冲突(" + multiSiteConflicts.size() + "条备案)");
        }

        List<ConsultationApplication.ApplicationStatus> activeAppStatuses = List.of(
                ConsultationApplication.ApplicationStatus.PENDING,
                ConsultationApplication.ApplicationStatus.DEPT_APPROVED,
                ConsultationApplication.ApplicationStatus.MED_APPROVED,
                ConsultationApplication.ApplicationStatus.LEADER_APPROVED
        );
        List<ConsultationApplication> consultConflicts =
                consultationApplicationRepository.findOverlapping(doctor, activeAppStatuses, startTime, endTime);
        if (!consultConflicts.isEmpty()) {
            hasConflict = true;
            details.add("申请时段与已有外出会诊申请冲突(" + consultConflicts.size() + "条申请)");
        }

        boolean frequencyWarning = false;
        String frequencyWarningMessage = null;
        YearMonth currentMonth = YearMonth.from(startTime);
        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay();

        long consultCount = consultationApplicationRepository.countByDoctorAndMonth(
                doctor, ConsultationApplication.ApplicationStatus.LEADER_APPROVED, monthStart, monthEnd);
        if (consultCount >= monthlyConsultLimit) {
            frequencyWarning = true;
            frequencyWarningMessage = "该医生本月外出会诊已达" + consultCount + "次，超过月度上限" + monthlyConsultLimit + "次";
        }

        return new ConflictCheckResult(hasConflict, details, frequencyWarning, frequencyWarningMessage);
    }

    @Transactional
    public ApprovalRecord approve(ApprovalRequest request) {
        ApprovalRecord.BusinessType businessType = ApprovalRecord.BusinessType.valueOf(request.getBusinessType());
        ApprovalRecord.ApprovalResult result = ApprovalRecord.ApprovalResult.valueOf(request.getResult());

        ApprovalRecord.ApprovalLevel currentLevel;
        if (businessType == ApprovalRecord.BusinessType.MULTI_SITE) {
            currentLevel = determineNextLevelForMultiSite(request.getBusinessId());
        } else {
            currentLevel = determineNextLevelForConsultation(request.getBusinessId());
        }

        ApprovalRecord record = ApprovalRecord.builder()
                .businessId(request.getBusinessId())
                .businessType(businessType)
                .approvalLevel(currentLevel)
                .result(result)
                .approver(request.getApprover())
                .comment(request.getComment())
                .approvalTime(LocalDateTime.now())
                .build();
        approvalRecordRepository.save(record);

        if (result == ApprovalRecord.ApprovalResult.REJECTED) {
            rejectBusiness(request.getBusinessId(), businessType, request.getComment());
        } else {
            advanceBusinessStatus(request.getBusinessId(), businessType, currentLevel);
        }

        return record;
    }

    private ApprovalRecord.ApprovalLevel determineNextLevelForMultiSite(Long businessId) {
        MultiSiteRegistration reg = multiSiteRegistrationRepository.findById(businessId)
                .orElseThrow(() -> new RuntimeException("备案记录不存在"));
        return switch (reg.getStatus()) {
            case PENDING -> ApprovalRecord.ApprovalLevel.DEPARTMENT;
            case DEPT_APPROVED -> ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS;
            case MED_APPROVED -> ApprovalRecord.ApprovalLevel.VICE_PRESIDENT;
            default -> throw new RuntimeException("当前状态不允许审批");
        };
    }

    private ApprovalRecord.ApprovalLevel determineNextLevelForConsultation(Long businessId) {
        ConsultationApplication app = consultationApplicationRepository.findById(businessId)
                .orElseThrow(() -> new RuntimeException("会诊申请不存在"));
        return switch (app.getStatus()) {
            case PENDING -> ApprovalRecord.ApprovalLevel.DEPARTMENT;
            case DEPT_APPROVED -> ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS;
            case MED_APPROVED -> ApprovalRecord.ApprovalLevel.VICE_PRESIDENT;
            default -> throw new RuntimeException("当前状态不允许审批");
        };
    }

    private void advanceBusinessStatus(Long businessId, ApprovalRecord.BusinessType businessType,
                                        ApprovalRecord.ApprovalLevel currentLevel) {
        if (businessType == ApprovalRecord.BusinessType.MULTI_SITE) {
            MultiSiteRegistration reg = multiSiteRegistrationRepository.findById(businessId)
                    .orElseThrow(() -> new RuntimeException("备案记录不存在"));
            reg.setStatus(switch (currentLevel) {
                case DEPARTMENT -> MultiSiteRegistration.RegistrationStatus.DEPT_APPROVED;
                case MEDICAL_AFFAIRS -> MultiSiteRegistration.RegistrationStatus.MED_APPROVED;
                case VICE_PRESIDENT -> MultiSiteRegistration.RegistrationStatus.LEADER_APPROVED;
            });
            multiSiteRegistrationRepository.save(reg);
        } else {
            ConsultationApplication app = consultationApplicationRepository.findById(businessId)
                    .orElseThrow(() -> new RuntimeException("会诊申请不存在"));
            app.setStatus(switch (currentLevel) {
                case DEPARTMENT -> ConsultationApplication.ApplicationStatus.DEPT_APPROVED;
                case MEDICAL_AFFAIRS -> ConsultationApplication.ApplicationStatus.MED_APPROVED;
                case VICE_PRESIDENT -> ConsultationApplication.ApplicationStatus.LEADER_APPROVED;
            });
            consultationApplicationRepository.save(app);
        }
    }

    private void rejectBusiness(Long businessId, ApprovalRecord.BusinessType businessType, String reason) {
        if (businessType == ApprovalRecord.BusinessType.MULTI_SITE) {
            MultiSiteRegistration reg = multiSiteRegistrationRepository.findById(businessId)
                    .orElseThrow(() -> new RuntimeException("备案记录不存在"));
            reg.setStatus(MultiSiteRegistration.RegistrationStatus.REJECTED);
            multiSiteRegistrationRepository.save(reg);
        } else {
            ConsultationApplication app = consultationApplicationRepository.findById(businessId)
                    .orElseThrow(() -> new RuntimeException("会诊申请不存在"));
            app.setStatus(ConsultationApplication.ApplicationStatus.REJECTED);
            app.setRejectReason(reason);
            consultationApplicationRepository.save(app);
        }
    }

    @Transactional
    public Violation registerViolation(ViolationRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));

        Violation violation = Violation.builder()
                .doctor(doctor)
                .description(request.getDescription())
                .violationTime(request.getViolationTime())
                .violationType(Violation.ViolationType.valueOf(request.getViolationType()))
                .handlingStatus(Violation.HandlingStatus.PENDING)
                .build();

        return violationRepository.save(violation);
    }

    @Transactional
    public Violation handleViolation(Long violationId, String handlingResult) {
        Violation violation = violationRepository.findById(violationId)
                .orElseThrow(() -> new RuntimeException("违规记录不存在"));
        violation.setHandlingStatus(Violation.HandlingStatus.RESOLVED);
        violation.setHandlingResult(handlingResult);
        return violationRepository.save(violation);
    }

    public ConflictCheckResult checkConflictForDoctor(Long doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        return checkConflicts(doctor, startTime, endTime);
    }

    public List<StatItem> getStatsByDepartment(String department, YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        List<Doctor> doctors = doctorRepository.findByDepartment(department);
        List<StatItem> stats = new ArrayList<>();
        for (Doctor doctor : doctors) {
            long multiCount = multiSiteRegistrationRepository.countByDoctorAndMonth(
                    doctor, MultiSiteRegistration.RegistrationStatus.LEADER_APPROVED, start, end);
            long consultCount = consultationApplicationRepository.countByDoctorAndMonth(
                    doctor, ConsultationApplication.ApplicationStatus.LEADER_APPROVED, start, end);
            long violationCount = violationRepository.countByDoctorAndPeriod(doctor, start, end);
            stats.add(new StatItem(doctor.getName(), multiCount + consultCount, violationCount));
        }
        return stats;
    }

    public List<StatItem> getStatsByDoctor(Long doctorId, YearMonth month) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        long multiCount = multiSiteRegistrationRepository.countByDoctorAndMonth(
                doctor, MultiSiteRegistration.RegistrationStatus.LEADER_APPROVED, start, end);
        long consultCount = consultationApplicationRepository.countByDoctorAndMonth(
                doctor, ConsultationApplication.ApplicationStatus.LEADER_APPROVED, start, end);
        long violationCount = violationRepository.countByDoctorAndPeriod(doctor, start, end);

        return List.of(
                new StatItem("多点执业", multiCount, 0),
                new StatItem("外出会诊", consultCount, 0),
                new StatItem("违规", violationCount, violationCount)
        );
    }

    public List<StatItem> getDepartmentSummary(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        List<Doctor> allDoctors = doctorRepository.findByActiveTrue();
        var departments = allDoctors.stream().map(Doctor::getDepartment).distinct().toList();

        List<StatItem> stats = new ArrayList<>();
        for (String dept : departments) {
            List<Doctor> deptDoctors = allDoctors.stream()
                    .filter(d -> d.getDepartment().equals(dept)).toList();

            long totalOuting = 0;
            long totalViolation = 0;
            for (Doctor d : deptDoctors) {
                totalOuting += multiSiteRegistrationRepository.countByDoctorAndMonth(
                        d, MultiSiteRegistration.RegistrationStatus.LEADER_APPROVED, start, end);
                totalOuting += consultationApplicationRepository.countByDoctorAndMonth(
                        d, ConsultationApplication.ApplicationStatus.LEADER_APPROVED, start, end);
                totalViolation += violationRepository.countByDoctorAndPeriod(d, start, end);
            }
            stats.add(new StatItem(dept, totalOuting, totalViolation));
        }
        return stats;
    }
}
