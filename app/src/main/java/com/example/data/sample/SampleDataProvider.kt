package com.example.data.sample

import com.example.data.model.*

object SampleDataProvider {

    val gyms: List<GymTenant> = listOf(
        GymTenant(
            gymId = "gym_jesa_ahd",
            tenantCode = "JESA-AHD-01",
            gymName = "JESA Iron Club",
            tagline = "Precision Strength & Conditioning",
            city = "Ahmedabad",
            state = "Gujarat",
            address = "3rd Floor, Titanium Square, Thaltej Cross Road, Ahmedabad 380054",
            contactPhone = "+91 98250 11234",
            contactEmail = "admin@jesaironclub.in",
            whatsappNumber = "+91 98250 11234",
            ownerName = "Rajeshbhai Patel",
            logoInitials = "JI",
            brandPrimaryHex = 0xFF176BFF,
            brandSecondaryHex = 0xFF0D44B5,
            isActive = true,
            registeredDate = "12 Jan 2025",
            appPackageId = "com.jesagymai.jesaironclub"
        ),
        GymTenant(
            gymId = "gym_shakti_srt",
            tenantCode = "SHAKTI-SRT-02",
            gymName = "Shakti Barbell Studio",
            tagline = "Surat's Premier Strength Hub",
            city = "Surat",
            state = "Gujarat",
            address = "402, Meridian Trade Center, Vesu Main Road, Surat 395007",
            contactPhone = "+91 98791 44510",
            contactEmail = "hello@shaktibarbell.in",
            whatsappNumber = "+91 98791 44510",
            ownerName = "Kiranbhai Desai",
            logoInitials = "SB",
            brandPrimaryHex = 0xFF2563EB,
            brandSecondaryHex = 0xFF1E3A8A,
            isActive = true,
            registeredDate = "04 Mar 2025",
            appPackageId = "com.jesagymai.shaktibarbell"
        ),
        GymTenant(
            gymId = "gym_apex_mum",
            tenantCode = "APEX-MUM-03",
            gymName = "Apex Strength Arena",
            tagline = "Built for Dedicated Athletes",
            city = "Mumbai",
            state = "Maharashtra",
            address = "Unit 2B, Crescent Plaza, Andheri West, Mumbai 400053",
            contactPhone = "+91 98204 77890",
            contactEmail = "desk@apexarena.in",
            whatsappNumber = "+91 98204 77890",
            ownerName = "Vikram Kulkarni",
            logoInitials = "AS",
            brandPrimaryHex = 0xFF0EA5E9,
            brandSecondaryHex = 0xFF0369A1,
            isActive = true,
            registeredDate = "19 May 2025",
            appPackageId = "com.jesagymai.apexarena"
        )
    )

    val plans: List<MembershipPlan> = listOf(
        // Ahmedabad
        MembershipPlan("plan_ahd_1m", "gym_jesa_ahd", "Monthly Core", 30, 1800, "Full gym floor access & locker", false),
        MembershipPlan("plan_ahd_3m", "gym_jesa_ahd", "Quarterly Pro", 90, 4800, "3 months full access + QR pass", true),
        MembershipPlan("plan_ahd_6m", "gym_jesa_ahd", "Half-Year Plus", 180, 8900, "6 months access + freeze option", false),
        MembershipPlan("plan_ahd_12m", "gym_jesa_ahd", "Annual Elite", 365, 15999, "Best value full-year membership", false),
        // Surat
        MembershipPlan("plan_srt_1m", "gym_shakti_srt", "Monthly Basic", 30, 1500, "General floor & cardio zone", false),
        MembershipPlan("plan_srt_3m", "gym_shakti_srt", "Quarterly Value", 90, 4100, "3 months unlimited check-ins", true),
        MembershipPlan("plan_srt_12m", "gym_shakti_srt", "Annual Strength", 365, 13900, "Full year access + guest pass", false),
        // Mumbai
        MembershipPlan("plan_mum_1m", "gym_apex_mum", "Monthly Metro", 30, 2800, "All-day access with locker", false),
        MembershipPlan("plan_mum_3m", "gym_apex_mum", "Quarterly Gold", 90, 7500, "90-day access + priority desk", true),
        MembershipPlan("plan_mum_12m", "gym_apex_mum", "Annual Platinum", 365, 24500, "365 days unrestricted entry", false)
    )

    val members: List<MemberRecord> = listOf(
        // JESA Iron Club (Ahmedabad)
        MemberRecord(
            memberId = "mem_ahd_001", gymId = "gym_jesa_ahd", memberCode = "JI-1001",
            fullName = "Aarav Patel", phone = "+91 98251 30112", email = "aarav.patel@example.in",
            gender = "Male", joinDate = "15 Jan 2026", planId = "plan_ahd_12m", planName = "Annual Elite",
            expiryDate = "15 Jan 2027", daysRemaining = 20, status = MembershipStatus.ACTIVE,
            feesDueInr = 0, lastCheckIn = "Today, 06:42 AM", visitsThisMonth = 21,
            emergencyContact = "+91 98251 30100"
        ),
        MemberRecord(
            memberId = "mem_ahd_002", gymId = "gym_jesa_ahd", memberCode = "JI-1002",
            fullName = "Priya Shah", phone = "+91 98982 44210", email = "priya.shah@example.in",
            gender = "Female", joinDate = "02 Oct 2026", planId = "plan_ahd_3m", planName = "Quarterly Pro",
            expiryDate = "31 Dec 2026", daysRemaining = 5, status = MembershipStatus.EXPIRING_SOON,
            feesDueInr = 4800, lastCheckIn = "Today, 07:15 AM", visitsThisMonth = 18,
            emergencyContact = "+91 98982 44200"
        ),
        MemberRecord(
            memberId = "mem_ahd_003", gymId = "gym_jesa_ahd", memberCode = "JI-1003",
            fullName = "Devansh Mehta", phone = "+91 97254 88109", email = "devansh.mehta@example.in",
            gender = "Male", joinDate = "10 Aug 2026", planId = "plan_ahd_3m", planName = "Quarterly Pro",
            expiryDate = "10 Nov 2026", daysRemaining = 0, status = MembershipStatus.EXPIRED,
            feesDueInr = 4800, lastCheckIn = "09 Nov 2026", visitsThisMonth = 0,
            emergencyContact = "+91 97254 88100"
        ),
        MemberRecord(
            memberId = "mem_ahd_004", gymId = "gym_jesa_ahd", memberCode = "JI-1004",
            fullName = "Kavya Joshi", phone = "+91 99099 22311", email = "kavya.joshi@example.in",
            gender = "Female", joinDate = "01 Jul 2026", planId = "plan_ahd_6m", planName = "Half-Year Plus",
            expiryDate = "30 Dec 2026", daysRemaining = 4, status = MembershipStatus.EXPIRING_SOON,
            feesDueInr = 0, lastCheckIn = "Yesterday, 06:20 PM", visitsThisMonth = 16,
            emergencyContact = "+91 99099 22300"
        ),
        MemberRecord(
            memberId = "mem_ahd_005", gymId = "gym_jesa_ahd", memberCode = "JI-1005",
            fullName = "Rohan Solanki", phone = "+91 98258 61240", email = "rohan.solanki@example.in",
            gender = "Male", joinDate = "05 Nov 2026", planId = "plan_ahd_6m", planName = "Half-Year Plus",
            expiryDate = "04 May 2027", daysRemaining = 129, status = MembershipStatus.ACTIVE,
            feesDueInr = 0, lastCheckIn = "Today, 07:02 AM", visitsThisMonth = 22,
            emergencyContact = "+91 98258 61200"
        ),
        MemberRecord(
            memberId = "mem_ahd_006", gymId = "gym_jesa_ahd", memberCode = "JI-1006",
            fullName = "Ananya Dave", phone = "+91 98795 19033", email = "ananya.dave@example.in",
            gender = "Female", joinDate = "01 Dec 2026", planId = "plan_ahd_1m", planName = "Monthly Core",
            expiryDate = "31 Dec 2026", daysRemaining = 5, status = MembershipStatus.EXPIRING_SOON,
            feesDueInr = 1800, lastCheckIn = "Yesterday, 08:10 AM", visitsThisMonth = 14,
            emergencyContact = "+91 98795 19000"
        ),
        MemberRecord(
            memberId = "mem_ahd_007", gymId = "gym_jesa_ahd", memberCode = "JI-1007",
            fullName = "Harshil Chauhan", phone = "+91 99240 55421", email = "harshil.c@example.in",
            gender = "Male", joinDate = "18 Sep 2026", planId = "plan_ahd_12m", planName = "Annual Elite",
            expiryDate = "18 Sep 2027", daysRemaining = 266, status = MembershipStatus.ACTIVE,
            feesDueInr = 0, lastCheckIn = "Today, 05:55 AM", visitsThisMonth = 24,
            emergencyContact = "+91 99240 55400"
        ),
        MemberRecord(
            memberId = "mem_ahd_008", gymId = "gym_jesa_ahd", memberCode = "JI-1008",
            fullName = "Neha Parmar", phone = "+91 98245 77012", email = "neha.parmar@example.in",
            gender = "Female", joinDate = "20 Oct 2026", planId = "plan_ahd_1m", planName = "Monthly Core",
            expiryDate = "20 Nov 2026", daysRemaining = 0, status = MembershipStatus.EXPIRED,
            feesDueInr = 1800, lastCheckIn = "18 Nov 2026", visitsThisMonth = 0,
            emergencyContact = "+91 98245 77000"
        ),
        MemberRecord(
            memberId = "mem_ahd_009", gymId = "gym_jesa_ahd", memberCode = "JI-1009",
            fullName = "Siddharth Rathod", phone = "+91 97121 90342", email = "sid.rathod@example.in",
            gender = "Male", joinDate = "01 Nov 2026", planId = "plan_ahd_3m", planName = "Quarterly Pro",
            expiryDate = "30 Jan 2027", daysRemaining = 35, status = MembershipStatus.ACTIVE,
            feesDueInr = 0, lastCheckIn = "Today, 08:04 AM", visitsThisMonth = 19,
            emergencyContact = "+91 97121 90300"
        ),
        MemberRecord(
            memberId = "mem_ahd_010", gymId = "gym_jesa_ahd", memberCode = "JI-1010",
            fullName = "Meera Vyas", phone = "+91 98253 11902", email = "meera.vyas@example.in",
            gender = "Female", joinDate = "12 Dec 2026", planId = "plan_ahd_3m", planName = "Quarterly Pro",
            expiryDate = "12 Mar 2027", daysRemaining = 76, status = MembershipStatus.ACTIVE,
            feesDueInr = 1200, lastCheckIn = "Yesterday, 07:30 PM", visitsThisMonth = 11,
            emergencyContact = "+91 98253 11900"
        ),

        // Shakti Barbell Studio (Surat) — isolated tenant
        MemberRecord(
            memberId = "mem_srt_001", gymId = "gym_shakti_srt", memberCode = "SB-2001",
            fullName = "Nikhil Ghevariya", phone = "+91 98792 10221", email = "nikhil.g@example.in",
            gender = "Male", joinDate = "01 Nov 2026", planId = "plan_srt_12m", planName = "Annual Strength",
            expiryDate = "01 Nov 2027", daysRemaining = 310, status = MembershipStatus.ACTIVE,
            feesDueInr = 0, lastCheckIn = "Today, 06:30 AM", visitsThisMonth = 20,
            emergencyContact = "+91 98792 10200"
        ),
        MemberRecord(
            memberId = "mem_srt_002", gymId = "gym_shakti_srt", memberCode = "SB-2002",
            fullName = "Mansi Kapadia", phone = "+91 98981 55320", email = "mansi.k@example.in",
            gender = "Female", joinDate = "04 Oct 2026", planId = "plan_srt_3m", planName = "Quarterly Value",
            expiryDate = "02 Jan 2027", daysRemaining = 7, status = MembershipStatus.EXPIRING_SOON,
            feesDueInr = 4100, lastCheckIn = "Yesterday, 06:00 PM", visitsThisMonth = 15,
            emergencyContact = "+91 98981 55300"
        ),
        MemberRecord(
            memberId = "mem_srt_003", gymId = "gym_shakti_srt", memberCode = "SB-2003",
            fullName = "Yash Savani", phone = "+91 97270 88910", email = "yash.s@example.in",
            gender = "Male", joinDate = "10 Sep 2026", planId = "plan_srt_3m", planName = "Quarterly Value",
            expiryDate = "09 Dec 2026", daysRemaining = 0, status = MembershipStatus.EXPIRED,
            feesDueInr = 4100, lastCheckIn = "08 Dec 2026", visitsThisMonth = 3,
            emergencyContact = "+91 97270 88900"
        ),

        // Apex Strength Arena (Mumbai) — isolated tenant
        MemberRecord(
            memberId = "mem_mum_001", gymId = "gym_apex_mum", memberCode = "AS-3001",
            fullName = "Aditya Deshmukh", phone = "+91 98201 66712", email = "aditya.d@example.in",
            gender = "Male", joinDate = "15 Aug 2026", planId = "plan_mum_12m", planName = "Annual Platinum",
            expiryDate = "15 Aug 2027", daysRemaining = 232, status = MembershipStatus.ACTIVE,
            feesDueInr = 0, lastCheckIn = "Today, 07:40 AM", visitsThisMonth = 22,
            emergencyContact = "+91 98201 66700"
        ),
        MemberRecord(
            memberId = "mem_mum_002", gymId = "gym_apex_mum", memberCode = "AS-3002",
            fullName = "Sneha Nair", phone = "+91 98209 34120", email = "sneha.n@example.in",
            gender = "Female", joinDate = "01 Oct 2026", planId = "plan_mum_3m", planName = "Quarterly Gold",
            expiryDate = "30 Dec 2026", daysRemaining = 4, status = MembershipStatus.EXPIRING_SOON,
            feesDueInr = 7500, lastCheckIn = "Yesterday, 07:00 PM", visitsThisMonth = 17,
            emergencyContact = "+91 98209 34100"
        )
    )

    val attendanceLogs: List<AttendanceRecord> = listOf(
        AttendanceRecord("att_01", "gym_jesa_ahd", "mem_ahd_009", "Siddharth Rathod", "JI-1009", "08:04 AM", "Today", "QR Scan", "qr_ahd_9f1a"),
        AttendanceRecord("att_02", "gym_jesa_ahd", "mem_ahd_002", "Priya Shah", "JI-1002", "07:15 AM", "Today", "QR Scan", "qr_ahd_4b8c"),
        AttendanceRecord("att_03", "gym_jesa_ahd", "mem_ahd_005", "Rohan Solanki", "JI-1005", "07:02 AM", "Today", "QR Scan", "qr_ahd_2e7d"),
        AttendanceRecord("att_04", "gym_jesa_ahd", "mem_ahd_001", "Aarav Patel", "JI-1001", "06:42 AM", "Today", "QR Scan", "qr_ahd_1a0f"),
        AttendanceRecord("att_05", "gym_jesa_ahd", "mem_ahd_007", "Harshil Chauhan", "JI-1007", "05:55 AM", "Today", "QR Scan", "qr_ahd_8c3e"),
        AttendanceRecord("att_06", "gym_jesa_ahd", "mem_ahd_004", "Kavya Joshi", "JI-1004", "06:20 PM", "Yesterday", "QR Scan", "qr_ahd_5f2b"),
        AttendanceRecord("att_07", "gym_shakti_srt", "mem_srt_001", "Nikhil Ghevariya", "SB-2001", "06:30 AM", "Today", "QR Scan", "qr_srt_7a9d"),
        AttendanceRecord("att_08", "gym_apex_mum", "mem_mum_001", "Aditya Deshmukh", "AS-3001", "07:40 AM", "Today", "QR Scan", "qr_mum_3c1f")
    )

    val payments: List<PaymentRecord> = listOf(
        // Ahmedabad
        PaymentRecord("pay_ahd_01", "gym_jesa_ahd", "mem_ahd_001", "Aarav Patel", "Annual Elite", 15999, "15 Dec 2026", PaymentMethod.UPI, PaymentStatus.PAID, "RCP-AHD-2401", "Renewal advance"),
        PaymentRecord("pay_ahd_02", "gym_jesa_ahd", "mem_ahd_005", "Rohan Solanki", "Half-Year Plus", 8900, "05 Dec 2026", PaymentMethod.CARD, PaymentStatus.PAID, "RCP-AHD-2402"),
        PaymentRecord("pay_ahd_03", "gym_jesa_ahd", "mem_ahd_007", "Harshil Chauhan", "Annual Elite", 15999, "02 Dec 2026", PaymentMethod.BANK_TRANSFER, PaymentStatus.PAID, "RCP-AHD-2403"),
        PaymentRecord("pay_ahd_04", "gym_jesa_ahd", "mem_ahd_009", "Siddharth Rathod", "Quarterly Pro", 4800, "10 Dec 2026", PaymentMethod.UPI, PaymentStatus.PAID, "RCP-AHD-2404"),
        PaymentRecord("pay_ahd_05", "gym_jesa_ahd", "mem_ahd_010", "Meera Vyas", "Quarterly Pro", 3600, "12 Dec 2026", PaymentMethod.CASH, PaymentStatus.PENDING, "RCP-AHD-2405", "₹1,200 balance due"),
        PaymentRecord("pay_ahd_06", "gym_jesa_ahd", "mem_ahd_002", "Priya Shah", "Quarterly Pro", 4800, "26 Dec 2026", PaymentMethod.UPI, PaymentStatus.PENDING, "INV-AHD-2406", "Renewal invoice"),
        PaymentRecord("pay_ahd_07", "gym_jesa_ahd", "mem_ahd_003", "Devansh Mehta", "Quarterly Pro", 4800, "10 Nov 2026", PaymentMethod.UPI, PaymentStatus.OVERDUE, "INV-AHD-2407", "Expired membership"),
        PaymentRecord("pay_ahd_08", "gym_jesa_ahd", "mem_ahd_008", "Neha Parmar", "Monthly Core", 1800, "20 Nov 2026", PaymentMethod.CASH, PaymentStatus.OVERDUE, "INV-AHD-2408"),
        PaymentRecord("pay_ahd_09", "gym_jesa_ahd", "mem_ahd_004", "Kavya Joshi", "Half-Year Plus", 8900, "18 Dec 2026", PaymentMethod.UPI, PaymentStatus.PAID, "RCP-AHD-2409"),
        // Surat
        PaymentRecord("pay_srt_01", "gym_shakti_srt", "mem_srt_001", "Nikhil Ghevariya", "Annual Strength", 13900, "04 Dec 2026", PaymentMethod.UPI, PaymentStatus.PAID, "RCP-SRT-1101"),
        PaymentRecord("pay_srt_02", "gym_shakti_srt", "mem_srt_002", "Mansi Kapadia", "Quarterly Value", 4100, "26 Dec 2026", PaymentMethod.UPI, PaymentStatus.PENDING, "INV-SRT-1102"),
        // Mumbai
        PaymentRecord("pay_mum_01", "gym_apex_mum", "mem_mum_001", "Aditya Deshmukh", "Annual Platinum", 24500, "08 Dec 2026", PaymentMethod.CARD, PaymentStatus.PAID, "RCP-MUM-9001"),
        PaymentRecord("pay_mum_02", "gym_apex_mum", "mem_mum_002", "Sneha Nair", "Quarterly Gold", 7500, "26 Dec 2026", PaymentMethod.UPI, PaymentStatus.PENDING, "INV-MUM-9002")
    )

    val expenses: List<ExpenseRecord> = listOf(
        // Ahmedabad
        ExpenseRecord("exp_ahd_01", "gym_jesa_ahd", "Commercial Floor Rent", ExpenseCategory.RENT, 18500, "01 Dec 2026", "Sample monthly rent"),
        ExpenseRecord("exp_ahd_02", "gym_jesa_ahd", "Electricity & AC Bill", ExpenseCategory.UTILITIES, 6400, "06 Dec 2026", "Torrent Power"),
        ExpenseRecord("exp_ahd_03", "gym_jesa_ahd", "Front Desk & Staff Salary", ExpenseCategory.SALARIES, 12000, "05 Dec 2026", "2 staff members"),
        ExpenseRecord("exp_ahd_04", "gym_jesa_ahd", "Treadmill Belt Servicing", ExpenseCategory.EQUIPMENT_MAINTENANCE, 2600, "14 Dec 2026"),
        ExpenseRecord("exp_ahd_05", "gym_jesa_ahd", "Local Digital Ads", ExpenseCategory.MARKETING, 1900, "19 Dec 2026"),
        // Surat
        ExpenseRecord("exp_srt_01", "gym_shakti_srt", "Studio Rent", ExpenseCategory.RENT, 11000, "01 Dec 2026"),
        ExpenseRecord("exp_srt_02", "gym_shakti_srt", "DGVCL Electricity", ExpenseCategory.UTILITIES, 2900, "07 Dec 2026"),
        // Mumbai
        ExpenseRecord("exp_mum_01", "gym_apex_mum", "Andheri Floor Lease", ExpenseCategory.RENT, 22000, "01 Dec 2026"),
        ExpenseRecord("exp_mum_02", "gym_apex_mum", "Reception Salaries", ExpenseCategory.SALARIES, 10500, "05 Dec 2026")
    )

    val platformSubscriptions: List<GymSubscriptionRecord> = listOf(
        GymSubscriptionRecord(
            subscriptionId = "sub_ahd_01",
            gymId = "gym_jesa_ahd",
            gymName = "JESA Iron Club",
            city = "Ahmedabad",
            tier = PlatformSubscriptionTier.ENTERPRISE,
            status = PlatformSubscriptionStatus.ACTIVE,
            monthlyFeeInr = PlatformSubscriptionTier.ENTERPRISE.monthlyFeeInr,
            renewalDate = "12 Jan 2027",
            seatsUsed = 342,
            seatsLimit = PlatformSubscriptionTier.ENTERPRISE.memberSeatLimit
        ),
        GymSubscriptionRecord(
            subscriptionId = "sub_srt_02",
            gymId = "gym_shakti_srt",
            gymName = "Shakti Barbell Studio",
            city = "Surat",
            tier = PlatformSubscriptionTier.PRO,
            status = PlatformSubscriptionStatus.ACTIVE,
            monthlyFeeInr = PlatformSubscriptionTier.PRO.monthlyFeeInr,
            renewalDate = "04 Jan 2027",
            seatsUsed = 214,
            seatsLimit = PlatformSubscriptionTier.PRO.memberSeatLimit
        ),
        GymSubscriptionRecord(
            subscriptionId = "sub_mum_03",
            gymId = "gym_apex_mum",
            gymName = "Apex Strength Arena",
            city = "Mumbai",
            tier = PlatformSubscriptionTier.PRO,
            status = PlatformSubscriptionStatus.PAST_DUE,
            monthlyFeeInr = PlatformSubscriptionTier.PRO.monthlyFeeInr,
            renewalDate = "19 Dec 2026",
            seatsUsed = 186,
            seatsLimit = PlatformSubscriptionTier.PRO.memberSeatLimit
        )
    )

    val demoAccounts: List<SessionUser> = listOf(
        SessionUser(
            userId = "usr_owner_ahd",
            displayName = "Rajeshbhai Patel",
            email = "admin@jesaironclub.in",
            role = UserRole.GYM_OWNER,
            gymId = "gym_jesa_ahd",
            memberId = null
        ),
        SessionUser(
            userId = "usr_member_ahd_01",
            displayName = "Aarav Patel",
            email = "aarav.patel@example.in",
            role = UserRole.GYM_MEMBER,
            gymId = "gym_jesa_ahd",
            memberId = "mem_ahd_001"
        )
    )
}
