package com.hospital.practice.config;

import com.hospital.practice.entity.*;
import com.hospital.practice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final ScheduleRepository scheduleRepository;
    private final MultiSiteRegistrationRepository multiSiteRegistrationRepository;
    private final ConsultationApplicationRepository consultationApplicationRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final ViolationRepository violationRepository;
    private final ConsultationReceiptRepository consultationReceiptRepository;
    private final ConsultationEvaluationRepository consultationEvaluationRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (doctorRepository.count() > 0) return;

        Doctor zhang = doctorRepository.save(Doctor.builder().name("张伟").department("心内科").employeeNo("D001").title("主任医师").phone("13800000001").active(true).build());
        Doctor li = doctorRepository.save(Doctor.builder().name("李芳").department("心内科").employeeNo("D002").title("副主任医师").phone("13800000002").active(true).build());
        Doctor wang = doctorRepository.save(Doctor.builder().name("王强").department("骨科").employeeNo("D003").title("主治医师").phone("13800000003").active(true).build());
        Doctor zhao = doctorRepository.save(Doctor.builder().name("赵敏").department("骨科").employeeNo("D004").title("副主任医师").phone("13800000004").active(true).build());
        Doctor chen = doctorRepository.save(Doctor.builder().name("陈静").department("神经内科").employeeNo("D005").title("主任医师").phone("13800000005").active(true).build());
        Doctor liu = doctorRepository.save(Doctor.builder().name("刘洋").department("神经内科").employeeNo("D006").title("主治医师").phone("13800000006").active(true).build());
        Doctor sun = doctorRepository.save(Doctor.builder().name("孙磊").department("普外科").employeeNo("D007").title("主任医师").phone("13800000007").active(true).build());
        Doctor zhou = doctorRepository.save(Doctor.builder().name("周婷").department("普外科").employeeNo("D008").title("副主任医师").phone("13800000008").active(true).build());

        LocalDateTime today8 = LocalDateTime.of(2026, 6, 11, 8, 0);
        LocalDateTime today12 = LocalDateTime.of(2026, 6, 11, 12, 0);
        LocalDateTime today14 = LocalDateTime.of(2026, 6, 11, 14, 0);
        LocalDateTime today17 = LocalDateTime.of(2026, 6, 11, 17, 0);
        LocalDateTime tomorrow8 = LocalDateTime.of(2026, 6, 12, 8, 0);
        LocalDateTime tomorrow12 = LocalDateTime.of(2026, 6, 12, 12, 0);
        LocalDateTime tomorrow14 = LocalDateTime.of(2026, 6, 12, 14, 0);
        LocalDateTime tomorrow17 = LocalDateTime.of(2026, 6, 12, 17, 0);

        scheduleRepository.saveAll(List.of(
                Schedule.builder().doctor(zhang).startTime(today8).endTime(today12).shiftType("上午门诊").location("心内科门诊1号诊室").build(),
                Schedule.builder().doctor(zhang).startTime(tomorrow8).endTime(tomorrow12).shiftType("上午门诊").location("心内科门诊1号诊室").build(),
                Schedule.builder().doctor(li).startTime(today14).endTime(today17).shiftType("下午门诊").location("心内科门诊2号诊室").build(),
                Schedule.builder().doctor(wang).startTime(today8).endTime(today17).shiftType("全天值班").location("骨科病房").build(),
                Schedule.builder().doctor(zhao).startTime(tomorrow8).endTime(tomorrow17).shiftType("全天值班").location("骨科病房").build(),
                Schedule.builder().doctor(chen).startTime(today8).endTime(today12).shiftType("上午门诊").location("神经内科门诊1号诊室").build(),
                Schedule.builder().doctor(liu).startTime(today14).endTime(today17).shiftType("下午门诊").location("神经内科门诊2号诊室").build(),
                Schedule.builder().doctor(sun).startTime(today8).endTime(today17).shiftType("手术日").location("手术室3").build(),
                Schedule.builder().doctor(zhou).startTime(tomorrow14).endTime(tomorrow17).shiftType("下午门诊").location("普外科门诊1号诊室").build()
        ));

        MultiSiteRegistration reg1 = multiSiteRegistrationRepository.save(
                MultiSiteRegistration.builder().doctor(zhang).targetInstitution("市第二人民医院")
                        .startTime(LocalDateTime.of(2026, 6, 15, 8, 0))
                        .endTime(LocalDateTime.of(2026, 6, 15, 17, 0))
                        .purpose("多点执业——心血管专科门诊").status(MultiSiteRegistration.RegistrationStatus.LEADER_APPROVED).build());
        MultiSiteRegistration reg2 = multiSiteRegistrationRepository.save(
                MultiSiteRegistration.builder().doctor(chen).targetInstitution("省中医院")
                        .startTime(LocalDateTime.of(2026, 6, 16, 9, 0))
                        .endTime(LocalDateTime.of(2026, 6, 16, 16, 0))
                        .purpose("多点执业——神经内科会诊指导").status(MultiSiteRegistration.RegistrationStatus.MED_APPROVED).build());
        MultiSiteRegistration reg3 = multiSiteRegistrationRepository.save(
                MultiSiteRegistration.builder().doctor(wang).targetInstitution("区中心医院")
                        .startTime(LocalDateTime.of(2026, 6, 17, 8, 0))
                        .endTime(LocalDateTime.of(2026, 6, 17, 12, 0))
                        .purpose("多点执业——骨科手术指导").status(MultiSiteRegistration.RegistrationStatus.PENDING).build());

        ConsultationApplication app1 = consultationApplicationRepository.save(
                ConsultationApplication.builder().doctor(zhang).targetInstitution("市第三人民医院")
                        .startTime(LocalDateTime.of(2026, 6, 13, 14, 0))
                        .endTime(LocalDateTime.of(2026, 6, 13, 17, 0))
                        .purpose("疑难心脏病会诊").status(ConsultationApplication.ApplicationStatus.LEADER_APPROVED).build());
        ConsultationApplication app2 = consultationApplicationRepository.save(
                ConsultationApplication.builder().doctor(zhang).targetInstitution("省人民医院")
                        .startTime(LocalDateTime.of(2026, 6, 18, 9, 0))
                        .endTime(LocalDateTime.of(2026, 6, 18, 12, 0))
                        .purpose("心律失常专题会诊").status(ConsultationApplication.ApplicationStatus.LEADER_APPROVED).build());
        ConsultationApplication app3 = consultationApplicationRepository.save(
                ConsultationApplication.builder().doctor(zhang).targetInstitution("市中医院")
                        .startTime(LocalDateTime.of(2026, 6, 20, 8, 0))
                        .endTime(LocalDateTime.of(2026, 6, 20, 12, 0))
                        .purpose("心衰患者联合会诊").status(ConsultationApplication.ApplicationStatus.LEADER_APPROVED).build());
        ConsultationApplication app4 = consultationApplicationRepository.save(
                ConsultationApplication.builder().doctor(zhang).targetInstitution("开发区医院")
                        .startTime(LocalDateTime.of(2026, 6, 22, 14, 0))
                        .endTime(LocalDateTime.of(2026, 6, 22, 17, 0))
                        .purpose("心血管介入会诊").status(ConsultationApplication.ApplicationStatus.DEPT_APPROVED).build());
        ConsultationApplication app5 = consultationApplicationRepository.save(
                ConsultationApplication.builder().doctor(li).targetInstitution("市妇幼保健院")
                        .startTime(LocalDateTime.of(2026, 6, 14, 9, 0))
                        .endTime(LocalDateTime.of(2026, 6, 14, 12, 0))
                        .purpose("妊娠合并心脏病会诊").status(ConsultationApplication.ApplicationStatus.MED_APPROVED).build());
        ConsultationApplication app6 = consultationApplicationRepository.save(
                ConsultationApplication.builder().doctor(sun).targetInstitution("县人民医院")
                        .startTime(LocalDateTime.of(2026, 6, 19, 8, 0))
                        .endTime(LocalDateTime.of(2026, 6, 19, 12, 0))
                        .purpose("腹腔镜手术指导会诊").status(ConsultationApplication.ApplicationStatus.PENDING).build());
        ConsultationApplication app7 = consultationApplicationRepository.save(
                ConsultationApplication.builder().doctor(zhao).targetInstitution("市骨科医院")
                        .startTime(LocalDateTime.of(2026, 6, 14, 8, 0))
                        .endTime(LocalDateTime.of(2026, 6, 14, 17, 0))
                        .purpose("关节置换手术会诊").status(ConsultationApplication.ApplicationStatus.LEADER_APPROVED).build());

        LocalDateTime baseTime = LocalDateTime.of(2026, 6, 10, 9, 0);

        approvalRecordRepository.saveAll(List.of(
                ApprovalRecord.builder().businessId(reg1.getId()).businessType(ApprovalRecord.BusinessType.MULTI_SITE)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("心内科主任刘明").comment("同意").approvalTime(baseTime).build(),
                ApprovalRecord.builder().businessId(reg1.getId()).businessType(ApprovalRecord.BusinessType.MULTI_SITE)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("医务科科长黄涛").comment("合规，同意").approvalTime(baseTime.plusHours(2)).build(),
                ApprovalRecord.builder().businessId(reg1.getId()).businessType(ApprovalRecord.BusinessType.MULTI_SITE)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.VICE_PRESIDENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("分管副院长吴刚").comment("批准").approvalTime(baseTime.plusHours(5)).build(),

                ApprovalRecord.builder().businessId(reg2.getId()).businessType(ApprovalRecord.BusinessType.MULTI_SITE)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("神经内科主任马丽").comment("同意").approvalTime(baseTime.plusDays(1)).build(),
                ApprovalRecord.builder().businessId(reg2.getId()).businessType(ApprovalRecord.BusinessType.MULTI_SITE)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("医务科科长黄涛").comment("同意").approvalTime(baseTime.plusDays(1).plusHours(3)).build(),

                ApprovalRecord.builder().businessId(app1.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("心内科主任刘明").comment("同意外出会诊").approvalTime(baseTime.plusDays(2)).build(),
                ApprovalRecord.builder().businessId(app1.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("医务科科长黄涛").comment("同意").approvalTime(baseTime.plusDays(2).plusHours(1)).build(),
                ApprovalRecord.builder().businessId(app1.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.VICE_PRESIDENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("分管副院长吴刚").comment("批准").approvalTime(baseTime.plusDays(2).plusHours(4)).build(),

                ApprovalRecord.builder().businessId(app2.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("心内科主任刘明").comment("同意").approvalTime(baseTime.plusDays(3)).build(),
                ApprovalRecord.builder().businessId(app2.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("医务科科长黄涛").comment("同意").approvalTime(baseTime.plusDays(3).plusHours(1)).build(),
                ApprovalRecord.builder().businessId(app2.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.VICE_PRESIDENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("分管副院长吴刚").comment("批准").approvalTime(baseTime.plusDays(3).plusHours(3)).build(),

                ApprovalRecord.builder().businessId(app3.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("心内科主任刘明").comment("同意").approvalTime(baseTime.plusDays(4)).build(),
                ApprovalRecord.builder().businessId(app3.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("医务科科长黄涛").comment("同意").approvalTime(baseTime.plusDays(4).plusHours(2)).build(),
                ApprovalRecord.builder().businessId(app3.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.VICE_PRESIDENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("分管副院长吴刚").comment("批准").approvalTime(baseTime.plusDays(4).plusHours(5)).build(),

                ApprovalRecord.builder().businessId(app4.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("心内科主任刘明").comment("同意").approvalTime(baseTime.plusDays(5)).build(),

                ApprovalRecord.builder().businessId(app5.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("心内科主任刘明").comment("同意").approvalTime(baseTime.plusDays(3)).build(),
                ApprovalRecord.builder().businessId(app5.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("医务科科长黄涛").comment("同意").approvalTime(baseTime.plusDays(3).plusHours(2)).build(),

                ApprovalRecord.builder().businessId(app7.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.DEPARTMENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("骨科主任韩超").comment("同意").approvalTime(baseTime.plusDays(2)).build(),
                ApprovalRecord.builder().businessId(app7.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.MEDICAL_AFFAIRS).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("医务科科长黄涛").comment("同意").approvalTime(baseTime.plusDays(2).plusHours(3)).build(),
                ApprovalRecord.builder().businessId(app7.getId()).businessType(ApprovalRecord.BusinessType.CONSULTATION)
                        .approvalLevel(ApprovalRecord.ApprovalLevel.VICE_PRESIDENT).result(ApprovalRecord.ApprovalResult.APPROVED)
                        .approver("分管副院长吴刚").comment("批准").approvalTime(baseTime.plusDays(2).plusHours(6)).build()
        ));

        violationRepository.saveAll(List.of(
                Violation.builder().doctor(wang).description("2026年5月20日未经批准私自前往区中心医院执业")
                        .violationTime(LocalDateTime.of(2026, 5, 20, 9, 0))
                        .violationType(Violation.ViolationType.UNAUTHORIZED_PRACTICE)
                        .handlingStatus(Violation.HandlingStatus.RESOLVED)
                        .handlingResult("通报批评，扣发当月绩效2000元").build(),
                Violation.builder().doctor(liu).description("2026年5月28日外出会诊收取非法好处费5000元")
                        .violationTime(LocalDateTime.of(2026, 5, 28, 14, 0))
                        .violationType(Violation.ViolationType.ILLEGAL_CONSULTATION_FEE)
                        .handlingStatus(Violation.HandlingStatus.RESOLVED)
                        .handlingResult("记过处分，追缴非法所得，取消当年评优资格").build(),
                Violation.builder().doctor(sun).description("2026年6月5日未经审批前往乡镇卫生院会诊")
                        .violationTime(LocalDateTime.of(2026, 6, 5, 10, 0))
                        .violationType(Violation.ViolationType.UNAUTHORIZED_PRACTICE)
                        .handlingStatus(Violation.HandlingStatus.PENDING)
                        .build()
        ));

        app1.setReceiptStatus(ConsultationApplication.ReceiptStatus.SUBMITTED);
        consultationApplicationRepository.save(app1);
        app7.setReceiptStatus(ConsultationApplication.ReceiptStatus.SUBMITTED);
        consultationApplicationRepository.save(app7);

        ConsultationReceipt receipt1 = consultationReceiptRepository.save(
                ConsultationReceipt.builder()
                        .application(app1)
                        .actualArrivalTime(LocalDateTime.of(2026, 6, 13, 13, 55))
                        .consultationTarget("王某某，男，65岁，冠心病、心力衰竭")
                        .processSummary("患者因反复胸闷气促入院，心脏超声提示EF35%。详细询问病史，查阅各项检查资料，调整心衰治疗方案，建议加用ARNI类药物，优化利尿剂使用。向患者及家属交待病情及注意事项。会诊过程顺利，达到预期会诊目的。")
                        .submittedAt(LocalDateTime.of(2026, 6, 13, 18, 30))
                        .status(ConsultationReceipt.ReceiptStatus.NORMAL)
                        .build());

        ConsultationReceipt receipt7 = consultationReceiptRepository.save(
                ConsultationReceipt.builder()
                        .application(app7)
                        .actualArrivalTime(LocalDateTime.of(2026, 6, 14, 8, 10))
                        .consultationTarget("李某某，女，72岁，右膝关节骨性关节炎")
                        .processSummary("患者右膝关节疼痛3年，加重1月。查体：右膝内翻畸形，活动受限。X线示关节间隙明显狭窄。建议行人工全膝关节置换术，完善术前检查，评估手术风险。已与患者及家属沟通手术方案及预后。")
                        .submittedAt(LocalDateTime.of(2026, 6, 14, 17, 45))
                        .status(ConsultationReceipt.ReceiptStatus.NORMAL)
                        .build());

        consultationEvaluationRepository.saveAll(List.of(
                ConsultationEvaluation.builder()
                        .application(app1)
                        .score(5)
                        .comment("张主任医术精湛，态度认真负责，会诊意见非常专业，对我们临床诊治帮助很大！")
                        .evaluator("市三院心内科 陈主任")
                        .evaluatedAt(LocalDateTime.of(2026, 6, 14, 10, 0))
                        .flagForAttention(false)
                        .build(),
                ConsultationEvaluation.builder()
                        .application(app7)
                        .score(2)
                        .comment("会诊迟到，沟通不够充分，部分检查建议不切实际。")
                        .evaluator("市骨科医院 医务科")
                        .evaluatedAt(LocalDateTime.of(2026, 6, 15, 9, 30))
                        .flagForAttention(true)
                        .build()
        ));
    }
}
