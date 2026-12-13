package com.example.data.model

enum class UserRole(
    val displayName: String,
    val shortBadge: String,
    val description: String,
    val isMunicipalStaff: Boolean = false,
    val isPoliceStaff: Boolean = false,
    val isSuperAdmin: Boolean = false
) {
    CITIZEN(
        displayName = "Citizen",
        shortBadge = "Citizen",
        description = "Submit civic complaints, report stolen property, and report sightings."
    ),
    MUNICIPAL_ADMIN(
        displayName = "Municipal Administrator",
        shortBadge = "Muni Admin",
        description = "Triage complaints, assign departments & supervisors, verify completion.",
        isMunicipalStaff = true
    ),
    DEPARTMENT_OFFICER(
        displayName = "Department Officer",
        shortBadge = "Dept Officer",
        description = "Manage complaints routed to your municipal department.",
        isMunicipalStaff = true
    ),
    FIELD_SUPERVISOR(
        displayName = "Field Supervisor",
        shortBadge = "Supervisor",
        description = "Execute field work, update progress stages, and upload after-work photos.",
        isMunicipalStaff = true
    ),
    POLICE_ADMIN(
        displayName = "Police Administrator",
        shortBadge = "Police Admin",
        description = "Verify theft reports, assign officers, review sightings, and log recoveries.",
        isPoliceStaff = true
    ),
    POLICE_OFFICER(
        displayName = "Police Officer",
        shortBadge = "Officer",
        description = "Investigate assigned theft cases, review leads, and update recovery status.",
        isPoliceStaff = true
    ),
    SUPER_ADMIN(
        displayName = "Super Administrator",
        shortBadge = "Super Admin",
        description = "Full platform oversight, audit logs, and cross-agency supervision.",
        isMunicipalStaff = true,
        isPoliceStaff = true,
        isSuperAdmin = true
    )
}

enum class ComplaintCategory(val label: String, val defaultDepartment: String) {
    MISSING_MANHOLE_COVER("Missing Sewer Manhole Covers", "WASA Bahawalpur"),
    OPEN_DRAINAGE("Open Drainage", "WASA Bahawalpur"),
    SEWAGE_PROBLEM("Sewage Problems", "WASA Bahawalpur"),
    STANDING_WATER("Standing Water & Waterlogging", "WASA Bahawalpur"),
    GARBAGE_ACCUMULATION("Garbage Accumulation", "Bahawalpur Waste Management (BWMC)"),
    OVERFLOWING_DUSTBIN("Overflowing Dustbins", "Bahawalpur Waste Management (BWMC)"),
    DAMAGED_ROAD("Damaged Roads", "Municipal Roads & Infrastructure"),
    POTHOLES("Potholes", "Municipal Roads & Infrastructure"),
    BROKEN_STREETLIGHT("Broken Streetlights", "Municipal Streetlight Wing"),
    WATER_SUPPLY("Water Supply Problems", "WASA Water Supply Wing"),
    GAS_SUPPLY("Gas Supply Complaints", "SNGPL Coordination Desk"),
    ELECTRICITY("Electricity Complaints", "MEPCO Coordination Desk"),
    PUBLIC_CLEANLINESS("Public Cleanliness", "Bahawalpur Waste Management (BWMC)"),
    OTHER_CIVIC("Other Civic Issues", "Municipal General Operations")
}

enum class ComplaintStatusStage(
    val stageNumber: Int,
    val label: String,
    val defaultProgress: Int
) {
    SUBMITTED(1, "Submitted", 10),
    RECEIVED(2, "Received", 20),
    UNDER_REVIEW(3, "Under Review", 32),
    ASSIGNED_TO_DEPARTMENT(4, "Assigned to Department", 45),
    ASSIGNED_TO_SUPERVISOR(5, "Assigned to Supervisor/Contractor", 58),
    WORK_STARTED(6, "Work Started", 70),
    WORK_IN_PROGRESS(7, "Work in Progress", 82),
    WORK_COMPLETED(8, "Work Completed", 94),
    RESOLVED_VERIFIED(9, "Resolved and Verified", 100);

    val isResolved: Boolean get() = this == RESOLVED_VERIFIED
    val isPending: Boolean get() = stageNumber <= 2
    val isUnderReview: Boolean get() = stageNumber in 3..5
    val isActiveWork: Boolean get() = stageNumber in 6..8
}

enum class TheftCategory(val label: String, val isVehicle: Boolean = false, val isMobile: Boolean = false) {
    MOTORCYCLES("Motorcycles", isVehicle = true),
    CARS("Cars", isVehicle = true),
    MOBILE_PHONES("Mobile Phones", isMobile = true),
    LAPTOPS("Laptops"),
    BICYCLES("Bicycles"),
    WALLETS_BAGS("Wallets and Bags"),
    JEWELRY("Jewelry"),
    ELECTRONIC_EQUIPMENT("Electronic Equipment"),
    OTHER_VALUABLE("Other Valuable Property")
}

enum class TheftStatusStage(
    val stageNumber: Int,
    val label: String
) {
    REPORT_SUBMITTED(1, "Report Submitted"),
    AWAITING_VERIFICATION(2, "Awaiting Verification"),
    VERIFIED(3, "Verified"),
    FORWARDED_TO_POLICE(4, "Forwarded to Police"),
    INVESTIGATION_IN_PROGRESS(5, "Investigation in Progress"),
    POTENTIAL_MATCH_FOUND(6, "Potential Match Found"),
    PROPERTY_RECOVERED(7, "Property Recovered"),
    CASE_CLOSED(8, "Case Closed");

    val isActiveCase: Boolean get() = stageNumber in 1..6
}

enum class SightingVerificationStatus(val label: String) {
    PENDING_REVIEW("Pending Officer Verification"),
    VERIFIED_LEAD("Verified Lead"),
    DISMISSED("Closed / Unconfirmed")
}

data class BahawalpurArea(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val approxRadiusMeters: Double = 650.0,
    val defaultPoliceStation: String = "Police Station Civil Lines"
)

data class PoliceStationInfo(
    val name: String,
    val circle: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val coverageKeywords: List<String>
)

data class PoliceJurisdictionResult(
    val stationName: String,
    val circle: String,
    val phone: String,
    val detectedArea: String,
    val distanceKm: Double,
    val isLiveOnlineLookup: Boolean,
    val nearbyOptions: List<String>
)

object BahawalpurGeo {
    const val CENTER_LAT = 29.3956
    const val CENTER_LON = 71.6836

    val areas = listOf(
        BahawalpurArea("Model Town A", 29.3928, 71.6762, 600.0, "Police Station Civil Lines"),
        BahawalpurArea("Model Town B", 29.3879, 71.6710, 620.0, "Police Station Civil Lines"),
        BahawalpurArea("Model Town C", 29.3820, 71.6685, 580.0, "Police Station Civil Lines"),
        BahawalpurArea("Satellite Town", 29.3895, 71.6968, 700.0, "Police Station Satellite Town"),
        BahawalpurArea("Farid Gate", 29.4032, 71.6820, 520.0, "Police Station Kotwali"),
        BahawalpurArea("University Chowk", 29.3978, 71.6915, 550.0, "Police Station Civil Lines"),
        BahawalpurArea("Baghdad-ul-Jadid", 29.3768, 71.7565, 850.0, "Police Station Baghdad-ul-Jadeed"),
        BahawalpurArea("Shadab Colony", 29.3825, 71.6875, 560.0, "Police Station Civil Lines"),
        BahawalpurArea("Yazman Road", 29.3755, 71.6790, 650.0, "Police Station Saddar Bahawalpur"),
        BahawalpurArea("Circular Road", 29.4018, 71.6745, 540.0, "Police Station Kotwali"),
        BahawalpurArea("Trust Colony", 29.3845, 71.6992, 540.0, "Police Station Satellite Town"),
        BahawalpurArea("Cheema Town", 29.3792, 71.6612, 560.0, "Police Station Cantt"),
        BahawalpurArea("Hasilpur Road", 29.4045, 71.7115, 720.0, "Police Station Baghdad-ul-Jadeed"),
        BahawalpurArea("Noor Mahal Enclave", 29.3775, 71.6688, 520.0, "Police Station Cantt")
    )

    val policeStations = listOf(
        PoliceStationInfo(
            name = "Police Station Civil Lines",
            circle = "City Bahawalpur Circle",
            phone = "062-9250375",
            latitude = 29.3935,
            longitude = 71.6805,
            coverageKeywords = listOf("model town", "civil lines", "university chowk", "shadab", "victoria hospital")
        ),
        PoliceStationInfo(
            name = "Police Station Kotwali",
            circle = "City Bahawalpur Circle",
            phone = "062-2882115",
            latitude = 29.4042,
            longitude = 71.6812,
            coverageKeywords = listOf("farid gate", "kotwali", "circular road", "shahi bazaar", "machli bazaar")
        ),
        PoliceStationInfo(
            name = "Police Station Satellite Town",
            circle = "City Bahawalpur Circle",
            phone = "062-9239047",
            latitude = 29.3891,
            longitude = 71.6979,
            coverageKeywords = listOf("satellite town", "trust colony", "commercial area")
        ),
        PoliceStationInfo(
            name = "Police Station Baghdad-ul-Jadeed",
            circle = "City Bahawalpur Circle",
            phone = "062-2200400",
            latitude = 29.3795,
            longitude = 71.7510,
            coverageKeywords = listOf("baghdad", "iub", "islamia university", "hasilpur road")
        ),
        PoliceStationInfo(
            name = "Police Station Cantt",
            circle = "City Bahawalpur Circle",
            phone = "062-9255258",
            latitude = 29.3765,
            longitude = 71.6625,
            coverageKeywords = listOf("cantt", "noor mahal", "cheema town", "garrison")
        ),
        PoliceStationInfo(
            name = "Police Station Saddar Bahawalpur",
            circle = "Saddar Bahawalpur Circle",
            phone = "062-9255256",
            latitude = 29.3690,
            longitude = 71.6780,
            coverageKeywords = listOf("saddar", "yazman road", "dera nawab")
        )
    )

    fun nearestAreaName(lat: Double, lon: Double): String {
        return areas.minByOrNull { area ->
            haversineKm(lat, lon, area.latitude, area.longitude)
        }?.name ?: "Central Bahawalpur"
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
        return r * 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
    }
}
