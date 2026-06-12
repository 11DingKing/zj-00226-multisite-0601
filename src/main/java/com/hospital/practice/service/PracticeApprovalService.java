package com.hospital.practice.service;

import com.hospital.practice.dto.*;
import com.hospital.practice.entity.*;
import com.hospital.practice.repository.*;
import com.hospital.practice.util.TimeRangeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PracticeApprovalService {

    private final DoctorRepository doctorRepository;
    private final MultiSiteRegistrationRepository multiSiteRegistrationRepository;
    private final ConsultationApplicationRepository consultationApplicationRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final ScheduleRepository scheduleRepository;
    private final ViolationRepository violationRepository;
    private final ConsultationReceiptRepository consultationReceiptRepository;
    private final ConsultationEvaluationRepository consultationEvaluationRepository;

    @Value("${app.monthly-consult-limit}")
    private int monthlyConsultLimit;

    @Value("${app.receipt-deadline-hours}")
    private int receiptDeadlineHours;

    @Value("${app.low-score-threshold}")
    private int lowScoreThreshold;

    @Transactional
    public MultiSiteRegistration submitMultiSiteRegistration(MultiSiteRegistrationRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));

        TimeRangeUtils.validateTimeRange(request.getStartTime(), request.getEndTime(), "多点执业备案时段");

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

        TimeRangeUtils.validateTimeRange(request.getStartTime(), request.getEndTime(), "外出会诊时段");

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
        TimeRangeUtils.validateTimeRange(startTime, endTime, "申请时段");

        List<String> details = new ArrayList<>();
        boolean hasConflict = false;

        List<Schedule> scheduleCandidates = scheduleRepository.findPotentiallyOverlapping(doctor, startTime, endTime);
        List<Schedule> scheduleConflicts = scheduleCandidates.stream()
                .filter(s -> TimeRangeUtils.overlaps(s.getStartTime(), s.getEndTime(), startTime, endTime))
                .collect(Collectors.toList());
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
        List<MultiSiteRegistration> multiSiteCandidates =
                multiSiteRegistrationRepository.findPotentiallyOverlapping(doctor, activeStatuses, startTime, endTime);
        List<MultiSiteRegistration> multiSiteConflicts = multiSiteCandidates.stream()
                .filter(m -> TimeRangeUtils.overlaps(m.getStartTime(), m.getEndTime(), startTime, endTime))
                .collect(Collectors.toList());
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
        List<ConsultationApplication> consultCandidates =
                consultationApplicationRepository.findPotentiallyOverlapping(doctor, activeAppStatuses, startTime, endTime);
        List<ConsultationApplication> consultConflicts = consultCandidates.stream()
                .filter(c -> TimeRangeUtils.overlaps(c.getStartTime(), c.getEndTime(), startTime, endTime))
                .collect(Collectors.toList());
        if (!consultConflicts.isEmpty()) {
            hasConflict = true;
            details.add("申请时段与已有外出会诊申请冲突(" + consultConflicts.size() + "条申请)");
        }

        boolean frequencyWarning = false;
        String frequencyWarningMessage = null;
        YearMonth currentMonth = YearMonth.from(startTime);
        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay();

        List<ConsultationApplication.ApplicationStatus> inTransitStatuses = List.of(
                ConsultationApplication.ApplicationStatus.PENDING,
                ConsultationApplication.ApplicationStatus.DEPT_APPROVED,
                ConsultationApplication.ApplicationStatus.MED_APPROVED,
                ConsultationApplication.ApplicationStatus.LEADER_APPROVED
        );
        long consultCount = consultationApplicationRepository.countByDoctorAndStatusesAndMonth(
                doctor, inTransitStatuses, monthStart, monthEnd);
        if (consultCount >= monthlyConsultLimit) {
            frequencyWarning = true;
            frequencyWarningMessage = "该医生本月外出会诊已达" + consultCount + "次（含待审批在途），超过月度上限" + monthlyConsultLimit + "次";
        }

        return new ConflictCheckResult(hasConflict, details, frequencyWarning, frequencyWarningMessage);
    }

    @Transactional
    public ApprovalRecord approve(ApprovalRequest request) {
        ApprovalRecord.BusinessType businessType = ApprovalRecord.BusinessType.valueOf(request.getBusinessType());
        ApprovalRecord.ApprovalResult result = ApprovalRecord.ApprovalResult.valueOf(request.getResult());

        ApprovalRecord.ApprovalLevel currentLevel;
        LocalDateTime businessStartTime;
        LocalDateTime businessEndTime;
        Doctor doctor;

        if (businessType == ApprovalRecord.BusinessType.MULTI_SITE) {
            currentLevel = determineNextLevelForMultiSite(request.getBusinessId());
            MultiSiteRegistration reg = multiSiteRegistrationRepository.findById(request.getBusinessId())
                    .orElseThrow(() -> new RuntimeException("备案记录不存在"));
            businessStartTime = reg.getStartTime();
            businessEndTime = reg.getEndTime();
            doctor = reg.getDoctor();
        } else {
            currentLevel = determineNextLevelForConsultation(request.getBusinessId());
            ConsultationApplication app = consultationApplicationRepository.findById(request.getBusinessId())
                    .orElseThrow(() -> new RuntimeException("会诊申请不存在"));
            businessStartTime = app.getStartTime();
            businessEndTime = app.getEndTime();
            doctor = app.getDoctor();
        }

        if (result == ApprovalRecord.ApprovalResult.APPROVED) {
            TimeRangeUtils.validateTimeRange(businessStartTime, businessEndTime, "审批对象时段");
            ConflictCheckResult conflict = checkConflicts(doctor, businessStartTime, businessEndTime);
            if (conflict.isHasConflict()) {
                throw new RuntimeException("审批未通过：时段冲突，" + String.join("; ", conflict.getConflictDetails()));
            }
        }

        if (businessType == ApprovalRecord.BusinessType.CONSULTATION
                && result == ApprovalRecord.ApprovalResult.APPROVED
                && currentLevel == ApprovalRecord.ApprovalLevel.VICE_PRESIDENT) {
            ConsultationApplication app = consultationApplicationRepository.findById(request.getBusinessId())
                    .orElseThrow(() -> new RuntimeException("会诊申请不存在"));
            YearMonth currentMonth = YearMonth.from(app.getStartTime());
            LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
            LocalDateTime monthEnd = currentMonth.plusMonths(1).atDay(1).atStartOfDay();
            List<ConsultationApplication.ApplicationStatus> inTransitStatuses = List.of(
                    ConsultationApplication.ApplicationStatus.PENDING,
                    ConsultationApplication.ApplicationStatus.DEPT_APPROVED,
                    ConsultationApplication.ApplicationStatus.MED_APPROVED,
                    ConsultationApplication.ApplicationStatus.LEADER_APPROVED
            );
            long consultCount = consultationApplicationRepository.countByDoctorAndStatusesAndMonth(
                    app.getDoctor(), inTransitStatuses, monthStart, monthEnd);
            if (consultCount >= monthlyConsultLimit) {
                throw new RuntimeException("最终审批未通过：该医生本月外出会诊已达" + consultCount
                        + "次（含待审批在途），超过月度上限" + monthlyConsultLimit + "次");
            }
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

        if (request.getViolationTime() == null) {
            throw new RuntimeException("违规时间不能为空");
        }
        if (request.getViolationTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("违规时间不能晚于当前时间");
        }

        Violation.ViolationType violationType;
        try {
            violationType = Violation.ViolationType.valueOf(request.getViolationType());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("无效的违规类型: " + request.getViolationType());
        }

        Violation violation = Violation.builder()
                .doctor(doctor)
                .description(request.getDescription())
                .violationTime(request.getViolationTime())
                .violationType(violationType)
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
        TimeRangeUtils.validateTimeRange(startTime, endTime, "查询时段");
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
            stats.add(new StatItem(doctor.getName(), multiCount + consultCount, violationCount, multiCount, consultCount));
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
                new StatItem("多点执业备案", multiCount, 0, multiCount, 0),
                new StatItem("单次外出会诊", consultCount, 0, 0, consultCount),
                new StatItem("违规", violationCount, violationCount, 0, 0)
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

            long totalMulti = 0;
            long totalConsult = 0;
            long totalViolation = 0;
            for (Doctor d : deptDoctors) {
                totalMulti += multiSiteRegistrationRepository.countByDoctorAndMonth(
                        d, MultiSiteRegistration.RegistrationStatus.LEADER_APPROVED, start, end);
                totalConsult += consultationApplicationRepository.countByDoctorAndMonth(
                        d, ConsultationApplication.ApplicationStatus.LEADER_APPROVED, start, end);
                totalViolation += violationRepository.countByDoctorAndPeriod(d, start, end);
            }
            stats.add(new StatItem(dept, totalMulti + totalConsult, totalViolation, totalMulti, totalConsult));
        }
        return stats;
    }

    @Transactional
    public ConsultationReceipt submitReceipt(ConsultationReceiptRequest request) {
        ConsultationApplication app = consultationApplicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new RuntimeException("会诊申请不存在"));

        if (app.getStatus() != ConsultationApplication.ApplicationStatus.LEADER_APPROVED) {
            throw new RuntimeException("只有审批通过的会诊才能提交回执");
        }

        if (app.getReceiptStatus() == ConsultationApplication.ReceiptStatus.SUBMITTED) {
            throw new RuntimeException("该会诊已提交回执，不可重复提交");
        }

        if (consultationReceiptRepository.findByApplicationId(request.getApplicationId()).isPresent()) {
            throw new RuntimeException("该会诊已存在回执记录");
        }

        if (request.getActualArrivalTime() == null) {
            throw new RuntimeException("实际到岗时间不能为空");
        }
        if (request.getActualArrivalTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("实际到岗时间不能晚于当前时间");
        }

        TimeRangeUtils.validateTimeRange(app.getStartTime(), app.getEndTime(), "原申请会诊时段");

        LocalDateTime deadline = app.getEndTime().plusHours(receiptDeadlineHours);
        boolean isOverdue = LocalDateTime.now().isAfter(deadline);

        ConsultationReceipt receipt = ConsultationReceipt.builder()
                .application(app)
                .actualArrivalTime(request.getActualArrivalTime())
                .consultationTarget(request.getConsultationTarget())
                .processSummary(request.getProcessSummary())
                .submittedAt(LocalDateTime.now())
                .status(isOverdue ? ConsultationReceipt.ReceiptStatus.OVERDUE : ConsultationReceipt.ReceiptStatus.NORMAL)
                .build();

        app.setReceiptStatus(ConsultationApplication.ReceiptStatus.SUBMITTED);
        consultationApplicationRepository.save(app);

        if (isOverdue) {
            Violation violation = Violation.builder()
                    .doctor(app.getDoctor())
                    .description("外出会诊（" + app.getTargetInstitution() + "，" + app.getStartTime().toLocalDate() + "）逾期未按时提交回执")
                    .violationTime(deadline)
                    .violationType(Violation.ViolationType.LATE_RECEIPT)
                    .handlingStatus(Violation.HandlingStatus.PENDING)
                    .build();
            violationRepository.save(violation);
        }

        return consultationReceiptRepository.save(receipt);
    }

    @Transactional
    public ConsultationEvaluation submitEvaluation(ConsultationEvaluationRequest request) {
        ConsultationApplication app = consultationApplicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new RuntimeException("会诊申请不存在"));

        if (app.getStatus() != ConsultationApplication.ApplicationStatus.LEADER_APPROVED) {
            throw new RuntimeException("只有审批通过的会诊才能提交评价");
        }

        if (app.getReceiptStatus() != ConsultationApplication.ReceiptStatus.SUBMITTED) {
            throw new RuntimeException("请先提交会诊回执再进行评价");
        }

        if (consultationEvaluationRepository.findByApplicationId(request.getApplicationId()).isPresent()) {
            throw new RuntimeException("该会诊已存在评价记录");
        }

        boolean flagForAttention = request.getScore() < lowScoreThreshold;

        ConsultationEvaluation evaluation = ConsultationEvaluation.builder()
                .application(app)
                .score(request.getScore())
                .comment(request.getComment())
                .evaluator(request.getEvaluator())
                .evaluatedAt(LocalDateTime.now())
                .flagForAttention(flagForAttention)
                .build();

        return consultationEvaluationRepository.save(evaluation);
    }

    @Transactional
    public int processOverdueReceipts() {
        LocalDateTime deadline = LocalDateTime.now().minusHours(receiptDeadlineHours);

        List<ConsultationApplication> overdueApps = consultationApplicationRepository
                .findByStatusAndReceiptStatusAndEndTimeBefore(
                        ConsultationApplication.ApplicationStatus.LEADER_APPROVED,
                        ConsultationApplication.ReceiptStatus.PENDING,
                        deadline);

        int count = 0;
        for (ConsultationApplication app : overdueApps) {
            app.setReceiptStatus(ConsultationApplication.ReceiptStatus.OVERDUE);
            consultationApplicationRepository.save(app);

            LocalDateTime violationTime = app.getEndTime().plusHours(receiptDeadlineHours);
            Violation violation = Violation.builder()
                    .doctor(app.getDoctor())
                    .description("外出会诊（" + app.getTargetInstitution() + "，" + app.getStartTime().toLocalDate() + "）超过" + receiptDeadlineHours + "小时未提交回执")
                    .violationTime(violationTime)
                    .violationType(Violation.ViolationType.LATE_RECEIPT)
                    .handlingStatus(Violation.HandlingStatus.PENDING)
                    .build();
            violationRepository.save(violation);
            count++;
        }

        return count;
    }

    public List<QualityStatItem> getQualityStatsByDepartment(String department, YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        List<Doctor> doctors = doctorRepository.findByDepartment(department);
        List<QualityStatItem> stats = new ArrayList<>();
        for (Doctor doctor : doctors) {
            stats.add(calculateDoctorQualityStats(doctor, start, end));
        }
        return stats;
    }

    public QualityStatItem getQualityStatsByDoctor(Long doctorId, YearMonth month) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        return calculateDoctorQualityStats(doctor, start, end);
    }

    public List<QualityStatItem> getQualityDepartmentSummary(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        List<Doctor> allDoctors = doctorRepository.findByActiveTrue();
        var departments = allDoctors.stream().map(Doctor::getDepartment).distinct().toList();

        List<QualityStatItem> stats = new ArrayList<>();
        for (String dept : departments) {
            List<Doctor> deptDoctors = allDoctors.stream()
                    .filter(d -> d.getDepartment().equals(dept)).toList();

            long totalConsultations = 0;
            long receiptSubmittedCount = 0;
            long overdueCount = 0;
            double totalScore = 0;
            int evaluatedCount = 0;
            long lowScoreCount = 0;
            long flaggedCount = 0;

            for (Doctor d : deptDoctors) {
                QualityStatItem docStat = calculateDoctorQualityStats(d, start, end);
                totalConsultations += docStat.getTotalConsultations();
                receiptSubmittedCount += docStat.getReceiptSubmittedCount();
                overdueCount += docStat.getOverdueCount();
                if (docStat.getAverageScore() > 0) {
                    totalScore += docStat.getAverageScore() * docStat.getTotalConsultations();
                    evaluatedCount += docStat.getTotalConsultations();
                }
                lowScoreCount += docStat.getLowScoreCount();
                flaggedCount += docStat.getFlaggedCount();
            }

            double avgScore = evaluatedCount > 0 ? totalScore / evaluatedCount : 0.0;
            stats.add(new QualityStatItem(dept, totalConsultations, receiptSubmittedCount,
                    overdueCount, Math.round(avgScore * 100.0) / 100.0, lowScoreCount, flaggedCount));
        }
        return stats;
    }

    private QualityStatItem calculateDoctorQualityStats(Doctor doctor, LocalDateTime start, LocalDateTime end) {
        long totalConsultations = consultationApplicationRepository.countByDoctorAndMonth(
                doctor, ConsultationApplication.ApplicationStatus.LEADER_APPROVED, start, end);

        long receiptSubmittedCount = consultationReceiptRepository.countByDoctorAndPeriod(doctor, start, end);

        long overdueCount = consultationReceiptRepository.countByDoctorAndStatusAndPeriod(
                doctor, ConsultationReceipt.ReceiptStatus.OVERDUE, start, end);

        Double avgScoreObj = consultationEvaluationRepository.findAverageScoreByDoctorAndPeriod(doctor, start, end);
        double averageScore = avgScoreObj != null ? Math.round(avgScoreObj * 100.0) / 100.0 : 0.0;

        long lowScoreCount = consultationEvaluationRepository.countLowScoreByDoctorAndPeriod(
                doctor, lowScoreThreshold, start, end);

        long flaggedCount = consultationEvaluationRepository.countFlaggedByDoctorAndPeriod(doctor, start, end);

        return new QualityStatItem(doctor.getName(), totalConsultations, receiptSubmittedCount,
                overdueCount, averageScore, lowScoreCount, flaggedCount);
    }
}
