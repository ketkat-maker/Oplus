package com.donation.Oplus.Model.Enums;

import lombok.Getter;

import java.util.Set;

@Getter
public enum Permission {
    CREATE_AND_MANAGE_SYSTEM_ACCOUNTS(false),
    P_01_VERIFY_DONOR_ACCOUNTS(false),
    P_02_CREATE_EDIT_BLOOD_REQUESTS(false),
    P_03_REVIEW_APPROVE_BLOOD_REQUESTS(false),
    P_04_APPLY_DONOR_CREDIT(false),
    P_05_CREATE_EMERGENCY_AND_INCIDENTS(false),

    P_06_MANAGE_DONATION_SLOTS(true),
    P_07_RECORD_BLOOD_COLLECTION(true),
    P_08_APPROVE_REJECT_DONATIONS(true),
    P_09_MANAGE_INVENTORY(true),
    P_10_CONFIRM_SUPPLY_AND_ISSUE(true),
    P_11_MANAGE_TRANSFERS(true),

    P_12_VIEW_REPORTS_AND_FORECASTS(false);

    private final boolean bloodBankOnly;

    Permission(boolean bloodBankOnly) {
        this.bloodBankOnly = bloodBankOnly;
    }

    public static Set<Permission> allowedForHospitalWithoutBloodBank() {
        return Set.of(
                P_01_VERIFY_DONOR_ACCOUNTS,
                P_02_CREATE_EDIT_BLOOD_REQUESTS,
                P_03_REVIEW_APPROVE_BLOOD_REQUESTS,
                P_04_APPLY_DONOR_CREDIT,
                P_05_CREATE_EMERGENCY_AND_INCIDENTS,
                P_12_VIEW_REPORTS_AND_FORECASTS
        );
    }
}
