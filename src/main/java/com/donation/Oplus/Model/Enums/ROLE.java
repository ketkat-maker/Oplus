package com.donation.Oplus.Model.Enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static com.donation.Oplus.Model.Enums.Permission.*;

@Getter
public enum ROLE {

    // 1. أعلى سلطة إدارية في المحافظة + مدير بنك الدم الإقليمي
    GOVERNORATE_ADMIN(
            AccountTier.GOVERNORATE_ADMIN,
            false,
            allOperationalPermissions()
    ),

    // 2. مدير مستشفى
    HOSPITAL_MANAGER(
            AccountTier.HOSPITAL_MANAGER,
            true,
            Set.of(
                    P_01_VERIFY_DONOR_ACCOUNTS,
                    P_02_CREATE_EDIT_BLOOD_REQUESTS,
                    P_03_REVIEW_APPROVE_BLOOD_REQUESTS,
                    P_04_APPLY_DONOR_CREDIT,
                    P_05_CREATE_EMERGENCY_AND_INCIDENTS,
                    P_12_VIEW_REPORTS_AND_FORECASTS
            )
    ),

    // 3. طبيب
    DOCTOR(
            AccountTier.STAFF,
            true,
            Set.of(
                    P_02_CREATE_EDIT_BLOOD_REQUESTS,
                    P_03_REVIEW_APPROVE_BLOOD_REQUESTS,
                    P_05_CREATE_EMERGENCY_AND_INCIDENTS
            )
    ),

    // 4. فني معمل (بنك دم فقط 🩸)
    LAB_TECHNICIAN(
            AccountTier.STAFF,
            true,
            Set.of(
                    P_08_APPROVE_REJECT_DONATIONS,
                    P_09_MANAGE_INVENTORY
            )
    ),

    // 5. أخصائي بنك دم (بنك دم فقط 🩸)
    BLOOD_BANK_SPECIALIST(
            AccountTier.STAFF,
            true,
            Set.of(
                    P_09_MANAGE_INVENTORY,
                    P_10_CONFIRM_SUPPLY_AND_ISSUE,
                    P_11_MANAGE_TRANSFERS,
                    P_12_VIEW_REPORTS_AND_FORECASTS
            )
    ),

    // 6. تمريض / أخصائي سحب عينات (بنك دم فقط 🩸)
    PHLEBOTOMY_NURSE(
            AccountTier.STAFF,
            true,
            Set.of(
                    P_06_MANAGE_DONATION_SLOTS,
                    P_07_RECORD_BLOOD_COLLECTION
            )
    ),

    // 7. منسق استقبال / شؤون مرضى
    PATIENT_COORDINATOR(
            AccountTier.STAFF,
            true,
            Set.of(
                    P_01_VERIFY_DONOR_ACCOUNTS,
                    P_02_CREATE_EDIT_BLOOD_REQUESTS,
                    P_04_APPLY_DONOR_CREDIT
            )
    ),

    // 8. مسؤول تقارير وتحليل بيانات
    REPORT_ANALYST(
            AccountTier.STAFF,
            true,
            Set.of(P_12_VIEW_REPORTS_AND_FORECASTS)
    ),

    // 9. مدير النظام
    SYSTEM_ADMIN(
            AccountTier.SYSTEM_ADMIN,
            false,
            Set.of(CREATE_AND_MANAGE_SYSTEM_ACCOUNTS)
    );

    public enum AccountTier {
        SYSTEM_ADMIN,
        GOVERNORATE_ADMIN,
        HOSPITAL_MANAGER,
        STAFF
    }

    private final AccountTier tier;
    private final boolean requiresInstitution;
    private final Set<Permission> defaultPermissions;

    ROLE(AccountTier tier, boolean requiresInstitution, Set<Permission> defaultPermissions) {
        this.tier = tier;
        this.requiresInstitution = requiresInstitution;
        this.defaultPermissions = defaultPermissions;
    }

    // كل الصلاحيات التشغيلية (من غير صلاحية إدارة حسابات النظام)
    private static Set<Permission> allOperationalPermissions() {
        return Arrays.stream(Permission.values())
                .filter(p -> p != CREATE_AND_MANAGE_SYSTEM_ACCOUNTS)
                .collect(Collectors.toUnmodifiableSet());
    }

    // هل الدور ده مسموح في مستشفى بدون بنك دم (Hospital B)
    public boolean isAllowedInHospitalWithoutBloodBank() {
        return defaultPermissions.stream().noneMatch(Permission::isBloodBankOnly);
    }

    // هل الدور مسموح في نوع المؤسسة دي
    public boolean isAllowedIn(InstitutionType institutionType) {
        if (institutionType == InstitutionType.HOSPITAL_WITHOUT_BLOOD_BANK) {
            return isAllowedInHospitalWithoutBloodBank();
        }
        return true;
    }

    // الصلاحيات الافتراضية حسب نوع المؤسسة (خاصة لمدير المستشفى)
    public Set<Permission> resolveDefaultPermissions(InstitutionType institutionType) {
        if (this == HOSPITAL_MANAGER && institutionType != InstitutionType.HOSPITAL_WITHOUT_BLOOD_BANK) {
            return allOperationalPermissions(); // مدير مستشفى ببنك دم ياخد كل الصلاحيات التشغيلية
        }
        return this.defaultPermissions;
    }
}