import 'dart:math';

extension IterableFirstOrNull<T> on Iterable<T> {
  T? get firstOrNull => isEmpty ? null : first;
}

enum UserRole {
  citizen('Citizen', 'Citizen', 'Submit civic complaints, report stolen property, and report sightings.'),
  municipalAdmin('Municipal Administrator', 'Muni Admin', 'Triage complaints, assign departments & supervisors, verify completion.', isMunicipalStaff: true),
  departmentOfficer('Department Officer', 'Dept Officer', 'Manage complaints routed to your municipal department.', isMunicipalStaff: true),
  fieldSupervisor('Field Supervisor', 'Supervisor', 'Execute field work, update progress stages, and upload after-work photos.', isMunicipalStaff: true),
  policeAdmin('Police Administrator', 'Police Admin', 'Verify theft reports, assign officers, review sightings, and log recoveries.', isPoliceStaff: true),
  policeOfficer('Police Officer', 'Officer', 'Investigate assigned theft cases, review leads, and update recovery status.', isPoliceStaff: true),
  superAdmin('Super Administrator', 'Super Admin', 'Full platform oversight, audit logs, and cross-agency supervision.', isMunicipalStaff: true, isPoliceStaff: true, isSuperAdmin: true);

  final String displayName;
  final String shortBadge;
  final String description;
  final bool isMunicipalStaff;
  final bool isPoliceStaff;
  final bool isSuperAdmin;

  const UserRole(
    this.displayName,
    this.shortBadge,
    this.description, {
    this.isMunicipalStaff = false,
    this.isPoliceStaff = false,
    this.isSuperAdmin = false,
  });

  static UserRole fromName(String name) =>
      UserRole.values.firstWhere((e) => e.name == name, orElse: () => UserRole.citizen);
}

enum ComplaintCategory {
  missingManholeCover('Missing Sewer Manhole Covers', 'WASA Bahawalpur'),
  openDrainage('Open Drainage', 'WASA Bahawalpur'),
  sewageProblem('Sewage Problems', 'WASA Bahawalpur'),
  standingWater('Standing Water & Waterlogging', 'WASA Bahawalpur'),
  garbageAccumulation('Garbage Accumulation', 'Bahawalpur Waste Management (BWMC)'),
  overflowingDustbin('Overflowing Dustbins', 'Bahawalpur Waste Management (BWMC)'),
  damagedRoad('Damaged Roads', 'Municipal Roads & Infrastructure'),
  potholes('Potholes', 'Municipal Roads & Infrastructure'),
  brokenStreetlight('Broken Streetlights', 'Municipal Streetlight Wing'),
  waterSupply('Water Supply Problems', 'WASA Water Supply Wing'),
  gasSupply('Gas Supply Complaints', 'SNGPL Coordination Desk'),
  electricity('Electricity Complaints', 'MEPCO Coordination Desk'),
  publicCleanliness('Public Cleanliness', 'Bahawalpur Waste Management (BWMC)'),
  otherCivic('Other Civic Issues', 'Municipal General Operations');

  final String label;
  final String defaultDepartment;

  const ComplaintCategory(this.label, this.defaultDepartment);

  static ComplaintCategory fromName(String name) =>
      ComplaintCategory.values.firstWhere((e) => e.name == name, orElse: () => ComplaintCategory.otherCivic);
}

enum ComplaintStatusStage {
  submitted(1, 'Submitted', 10),
  received(2, 'Received', 20),
  underReview(3, 'Under Review', 32),
  assignedToDepartment(4, 'Assigned to Department', 45),
  assignedToSupervisor(5, 'Assigned to Supervisor/Contractor', 58),
  workStarted(6, 'Work Started', 70),
  workInProgress(7, 'Work in Progress', 82),
  workCompleted(8, 'Work Completed', 94),
  resolvedVerified(9, 'Resolved and Verified', 100);

  final int stageNumber;
  final String label;
  final int defaultProgress;

  const ComplaintStatusStage(this.stageNumber, this.label, this.defaultProgress);

  bool get isResolved => this == resolvedVerified;
  bool get isPending => stageNumber <= 2;
  bool get isUnderReview => stageNumber >= 3 && stageNumber <= 5;
  bool get isActiveWork => stageNumber >= 6 && stageNumber <= 8;

  static ComplaintStatusStage fromName(String name) =>
      ComplaintStatusStage.values.firstWhere((e) => e.name == name, orElse: () => ComplaintStatusStage.submitted);
}

enum TheftCategory {
  motorcycles('Motorcycles', isVehicle: true),
  cars('Cars', isVehicle: true),
  mobilePhones('Mobile Phones', isMobile: true),
  laptops('Laptops'),
  bicycles('Bicycles'),
  walletsBags('Wallets and Bags'),
  jewelry('Jewelry'),
  electronicEquipment('Electronic Equipment'),
  otherValuable('Other Valuable Property');

  final String label;
  final bool isVehicle;
  final bool isMobile;

  const TheftCategory(this.label, {this.isVehicle = false, this.isMobile = false});

  static TheftCategory fromName(String name) =>
      TheftCategory.values.firstWhere((e) => e.name == name, orElse: () => TheftCategory.otherValuable);
}

enum TheftStatusStage {
  reportSubmitted(1, 'Report Submitted'),
  awaitingVerification(2, 'Awaiting Verification'),
  verified(3, 'Verified'),
  forwardedToPolice(4, 'Forwarded to Police'),
  investigationInProgress(5, 'Investigation in Progress'),
  potentialMatchFound(6, 'Potential Match Found'),
  propertyRecovered(7, 'Property Recovered'),
  caseClosed(8, 'Case Closed');

  final int stageNumber;
  final String label;

  const TheftStatusStage(this.stageNumber, this.label);

  bool get isActiveCase => stageNumber >= 1 && stageNumber <= 6;

  static TheftStatusStage fromName(String name) =>
      TheftStatusStage.values.firstWhere((e) => e.name == name, orElse: () => TheftStatusStage.reportSubmitted);
}

enum SightingVerificationStatus {
  pendingReview('Pending Officer Verification'),
  verifiedLead('Verified Lead'),
  dismissed('Closed / Unconfirmed');

  final String label;

  const SightingVerificationStatus(this.label);

  static SightingVerificationStatus fromName(String name) =>
      SightingVerificationStatus.values.firstWhere((e) => e.name == name, orElse: () => SightingVerificationStatus.pendingReview);
}

class BahawalpurArea {
  final String name;
  final double latitude;
  final double longitude;
  final double approxRadiusMeters;
  final String defaultPoliceStation;

  const BahawalpurArea(
    this.name,
    this.latitude,
    this.longitude, {
    this.approxRadiusMeters = 620,
    required this.defaultPoliceStation,
  });
}

class PoliceStationInfo {
  final String name;
  final String circle;
  final String phone;
  final double latitude;
  final double longitude;
  final List<String> coverageKeywords;

  const PoliceStationInfo({
    required this.name,
    required this.circle,
    required this.phone,
    required this.latitude,
    required this.longitude,
    required this.coverageKeywords,
  });
}

class BahawalpurGeo {
  static const double centerLat = 29.3956;
  static const double centerLon = 71.6836;

  static const List<BahawalpurArea> areas = [
    BahawalpurArea('Model Town A', 29.3928, 71.6762, defaultPoliceStation: 'Police Station Civil Lines'),
    BahawalpurArea('Model Town B', 29.3879, 71.6710, defaultPoliceStation: 'Police Station Civil Lines'),
    BahawalpurArea('Model Town C', 29.3820, 71.6685, defaultPoliceStation: 'Police Station Civil Lines'),
    BahawalpurArea('Satellite Town', 29.3895, 71.6968, approxRadiusMeters: 700, defaultPoliceStation: 'Police Station Satellite Town'),
    BahawalpurArea('Farid Gate', 29.4032, 71.6820, approxRadiusMeters: 520, defaultPoliceStation: 'Police Station Kotwali'),
    BahawalpurArea('University Chowk', 29.3978, 71.6915, approxRadiusMeters: 550, defaultPoliceStation: 'Police Station Civil Lines'),
    BahawalpurArea('Baghdad-ul-Jadid', 29.3768, 71.7565, approxRadiusMeters: 850, defaultPoliceStation: 'Police Station Baghdad-ul-Jadeed'),
    BahawalpurArea('Shadab Colony', 29.3825, 71.6875, approxRadiusMeters: 560, defaultPoliceStation: 'Police Station Civil Lines'),
    BahawalpurArea('Yazman Road', 29.3755, 71.6790, approxRadiusMeters: 650, defaultPoliceStation: 'Police Station Saddar Bahawalpur'),
    BahawalpurArea('Circular Road', 29.4018, 71.6745, approxRadiusMeters: 540, defaultPoliceStation: 'Police Station Kotwali'),
    BahawalpurArea('Trust Colony', 29.3845, 71.6992, approxRadiusMeters: 540, defaultPoliceStation: 'Police Station Satellite Town'),
    BahawalpurArea('Cheema Town', 29.3792, 71.6612, approxRadiusMeters: 560, defaultPoliceStation: 'Police Station Cantt'),
    BahawalpurArea('Hasilpur Road', 29.4045, 71.7115, approxRadiusMeters: 720, defaultPoliceStation: 'Police Station Baghdad-ul-Jadeed'),
    BahawalpurArea('Noor Mahal Enclave', 29.3775, 71.6688, approxRadiusMeters: 520, defaultPoliceStation: 'Police Station Cantt'),
  ];

  static const List<PoliceStationInfo> policeStations = [
    PoliceStationInfo(
      name: 'Police Station Civil Lines',
      circle: 'City Bahawalpur Circle',
      phone: '062-9250375',
      latitude: 29.3935,
      longitude: 71.6805,
      coverageKeywords: ['model town', 'civil lines', 'university chowk', 'shadab', 'victoria hospital'],
    ),
    PoliceStationInfo(
      name: 'Police Station Kotwali',
      circle: 'City Bahawalpur Circle',
      phone: '062-2882115',
      latitude: 29.4042,
      longitude: 71.6812,
      coverageKeywords: ['farid gate', 'kotwali', 'circular road', 'shahi bazaar', 'machli bazaar'],
    ),
    PoliceStationInfo(
      name: 'Police Station Satellite Town',
      circle: 'City Bahawalpur Circle',
      phone: '062-9239047',
      latitude: 29.3891,
      longitude: 71.6979,
      coverageKeywords: ['satellite town', 'trust colony', 'commercial area'],
    ),
    PoliceStationInfo(
      name: 'Police Station Baghdad-ul-Jadeed',
      circle: 'City Bahawalpur Circle',
      phone: '062-2200400',
      latitude: 29.3795,
      longitude: 71.7510,
      coverageKeywords: ['baghdad', 'iub', 'islamia university', 'hasilpur road'],
    ),
    PoliceStationInfo(
      name: 'Police Station Cantt',
      circle: 'City Bahawalpur Circle',
      phone: '062-9255258',
      latitude: 29.3765,
      longitude: 71.6625,
      coverageKeywords: ['cantt', 'noor mahal', 'cheema town', 'garrison'],
    ),
    PoliceStationInfo(
      name: 'Police Station Saddar Bahawalpur',
      circle: 'Saddar Bahawalpur Circle',
      phone: '062-9255256',
      latitude: 29.3690,
      longitude: 71.6780,
      coverageKeywords: ['saddar', 'yazman road', 'dera nawab'],
    ),
  ];

  static String nearestAreaName(double lat, double lon) {
    BahawalpurArea best = areas.first;
    double bestDist = double.infinity;
    for (final a in areas) {
      final d = haversineKm(lat, lon, a.latitude, a.longitude);
      if (d < bestDist) {
        bestDist = d;
        best = a;
      }
    }
    return best.name;
  }

  static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
    const r = 6371.0;
    final dLat = (lat2 - lat1) * pi / 180.0;
    final dLon = (lon2 - lon1) * pi / 180.0;
    final a = sin(dLat / 2) * sin(dLat / 2) +
        cos(lat1 * pi / 180.0) * cos(lat2 * pi / 180.0) * sin(dLon / 2) * sin(dLon / 2);
    return r * 2 * atan2(sqrt(a), sqrt(1 - a));
  }
}

class UserModel {
  final String id;
  final String fullName;
  final String maskedCnic;
  final String phoneNumber;
  final String passwordHash;
  final UserRole role;
  final String departmentOrStation;
  final String publicDisplayName;
  final bool isDemoAccount;
  final int createdAt;

  const UserModel({
    required this.id,
    required this.fullName,
    required this.maskedCnic,
    required this.phoneNumber,
    required this.passwordHash,
    required this.role,
    required this.departmentOrStation,
    required this.publicDisplayName,
    this.isDemoAccount = true,
    required this.createdAt,
  });

  Map<String, dynamic> toMap() => {
        'id': id,
        'fullName': fullName,
        'maskedCnic': maskedCnic,
        'phoneNumber': phoneNumber,
        'passwordHash': passwordHash,
        'role': role.name,
        'departmentOrStation': departmentOrStation,
        'publicDisplayName': publicDisplayName,
        'isDemoAccount': isDemoAccount ? 1 : 0,
        'createdAt': createdAt,
      };

  factory UserModel.fromMap(Map<String, dynamic> m) => UserModel(
        id: m['id'] as String,
        fullName: m['fullName'] as String,
        maskedCnic: m['maskedCnic'] as String,
        phoneNumber: m['phoneNumber'] as String,
        passwordHash: m['passwordHash'] as String,
        role: UserRole.fromName(m['role'] as String),
        departmentOrStation: m['departmentOrStation'] as String,
        publicDisplayName: m['publicDisplayName'] as String,
        isDemoAccount: (m['isDemoAccount'] as int) == 1,
        createdAt: m['createdAt'] as int,
      );
}

class ComplaintModel {
  final String trackingId;
  final String reporterUserId;
  final String title;
  final ComplaintCategory category;
  final String description;
  final String areaName;
  final double latitude;
  final double longitude;
  final ComplaintStatusStage status;
  final String assignedDepartment;
  final String supervisorDisplayName;
  final String? workStartDate;
  final String? estimatedCompletionDate;
  final String? confirmedCompletionDate;
  final int progressPercent;
  final String latestUpdate;
  final String? beforePhotoUri;
  final String? afterPhotoUri;
  final int createdAt;
  final int updatedAt;
  final bool isDemoRecord;

  const ComplaintModel({
    required this.trackingId,
    required this.reporterUserId,
    required this.title,
    required this.category,
    required this.description,
    required this.areaName,
    required this.latitude,
    required this.longitude,
    required this.status,
    required this.assignedDepartment,
    required this.supervisorDisplayName,
    this.workStartDate,
    this.estimatedCompletionDate,
    this.confirmedCompletionDate,
    required this.progressPercent,
    required this.latestUpdate,
    this.beforePhotoUri,
    this.afterPhotoUri,
    required this.createdAt,
    required this.updatedAt,
    this.isDemoRecord = true,
  });

  ComplaintModel copyWith({
    ComplaintStatusStage? status,
    String? assignedDepartment,
    String? supervisorDisplayName,
    String? workStartDate,
    String? estimatedCompletionDate,
    String? confirmedCompletionDate,
    int? progressPercent,
    String? latestUpdate,
    String? afterPhotoUri,
    int? updatedAt,
  }) =>
      ComplaintModel(
        trackingId: trackingId,
        reporterUserId: reporterUserId,
        title: title,
        category: category,
        description: description,
        areaName: areaName,
        latitude: latitude,
        longitude: longitude,
        status: status ?? this.status,
        assignedDepartment: assignedDepartment ?? this.assignedDepartment,
        supervisorDisplayName: supervisorDisplayName ?? this.supervisorDisplayName,
        workStartDate: workStartDate ?? this.workStartDate,
        estimatedCompletionDate: estimatedCompletionDate ?? this.estimatedCompletionDate,
        confirmedCompletionDate: confirmedCompletionDate ?? this.confirmedCompletionDate,
        progressPercent: progressPercent ?? this.progressPercent,
        latestUpdate: latestUpdate ?? this.latestUpdate,
        beforePhotoUri: beforePhotoUri,
        afterPhotoUri: afterPhotoUri ?? this.afterPhotoUri,
        createdAt: createdAt,
        updatedAt: updatedAt ?? this.updatedAt,
        isDemoRecord: isDemoRecord,
      );

  Map<String, dynamic> toMap() => {
        'trackingId': trackingId,
        'reporterUserId': reporterUserId,
        'title': title,
        'category': category.name,
        'description': description,
        'areaName': areaName,
        'latitude': latitude,
        'longitude': longitude,
        'status': status.name,
        'assignedDepartment': assignedDepartment,
        'supervisorDisplayName': supervisorDisplayName,
        'workStartDate': workStartDate,
        'estimatedCompletionDate': estimatedCompletionDate,
        'confirmedCompletionDate': confirmedCompletionDate,
        'progressPercent': progressPercent,
        'latestUpdate': latestUpdate,
        'beforePhotoUri': beforePhotoUri,
        'afterPhotoUri': afterPhotoUri,
        'createdAt': createdAt,
        'updatedAt': updatedAt,
        'isDemoRecord': isDemoRecord ? 1 : 0,
      };

  factory ComplaintModel.fromMap(Map<String, dynamic> m) => ComplaintModel(
        trackingId: m['trackingId'] as String,
        reporterUserId: m['reporterUserId'] as String,
        title: m['title'] as String,
        category: ComplaintCategory.fromName(m['category'] as String),
        description: m['description'] as String,
        areaName: m['areaName'] as String,
        latitude: (m['latitude'] as num).toDouble(),
        longitude: (m['longitude'] as num).toDouble(),
        status: ComplaintStatusStage.fromName(m['status'] as String),
        assignedDepartment: m['assignedDepartment'] as String,
        supervisorDisplayName: m['supervisorDisplayName'] as String,
        workStartDate: m['workStartDate'] as String?,
        estimatedCompletionDate: m['estimatedCompletionDate'] as String?,
        confirmedCompletionDate: m['confirmedCompletionDate'] as String?,
        progressPercent: m['progressPercent'] as int,
        latestUpdate: m['latestUpdate'] as String,
        beforePhotoUri: m['beforePhotoUri'] as String?,
        afterPhotoUri: m['afterPhotoUri'] as String?,
        createdAt: m['createdAt'] as int,
        updatedAt: m['updatedAt'] as int,
        isDemoRecord: (m['isDemoRecord'] as int) == 1,
      );
}

class ComplaintTimelineEntry {
  final int? id;
  final String trackingId;
  final ComplaintStatusStage stage;
  final String note;
  final String actorDisplay;
  final int timestamp;

  const ComplaintTimelineEntry({
    this.id,
    required this.trackingId,
    required this.stage,
    required this.note,
    required this.actorDisplay,
    required this.timestamp,
  });

  Map<String, dynamic> toMap() => {
        if (id != null) 'id': id,
        'trackingId': trackingId,
        'stage': stage.name,
        'note': note,
        'actorDisplay': actorDisplay,
        'timestamp': timestamp,
      };

  factory ComplaintTimelineEntry.fromMap(Map<String, dynamic> m) => ComplaintTimelineEntry(
        id: m['id'] as int?,
        trackingId: m['trackingId'] as String,
        stage: ComplaintStatusStage.fromName(m['stage'] as String),
        note: m['note'] as String,
        actorDisplay: m['actorDisplay'] as String,
        timestamp: m['timestamp'] as int,
      );
}

class TheftReportModel {
  final String caseId;
  final String victimUserId;
  final String victimFullNamePrivate;
  final String victimPhonePrivate;
  final String altContactPrivate;
  final bool cnicVerifiedDemo;
  final bool submittedFromBorrowedDevice;
  final TheftCategory category;
  final String itemTitle;
  final String theftDateTimeDisplay;
  final String lastKnownArea;
  final String lastKnownLandmarkPrivate;
  final double latitude;
  final double longitude;
  final String incidentDescription;
  final String? photoUri;
  final String evidenceNotes;
  final String witnessInfoPrivate;
  final String policeStation;
  final String existingFirNumber;
  final String mobileBrand;
  final String mobileModel;
  final String itemColor;
  final String imei1;
  final String imei2;
  final String simNumberPrivate;
  final String serialNumber;
  final String identifyingMarks;
  final String vehicleType;
  final String vehicleMakeModel;
  final String registrationNumber;
  final String modelYear;
  final String chassisNumber;
  final String engineNumber;
  final TheftStatusStage status;
  final bool isOfficiallyVerified;
  final bool isFlagged;
  final String? assignedOfficerId;
  final String? assignedOfficerName;
  final String privateInvestigationNotes;
  final String? recoveredPhotoUri;
  final String latestPublicUpdate;
  final int createdAt;
  final int updatedAt;
  final bool isDemoRecord;

  const TheftReportModel({
    required this.caseId,
    required this.victimUserId,
    required this.victimFullNamePrivate,
    required this.victimPhonePrivate,
    this.altContactPrivate = '',
    this.cnicVerifiedDemo = true,
    this.submittedFromBorrowedDevice = false,
    required this.category,
    required this.itemTitle,
    required this.theftDateTimeDisplay,
    required this.lastKnownArea,
    this.lastKnownLandmarkPrivate = '',
    required this.latitude,
    required this.longitude,
    required this.incidentDescription,
    this.photoUri,
    this.evidenceNotes = '',
    this.witnessInfoPrivate = '',
    required this.policeStation,
    this.existingFirNumber = '',
    this.mobileBrand = '',
    this.mobileModel = '',
    this.itemColor = '',
    this.imei1 = '',
    this.imei2 = '',
    this.simNumberPrivate = '',
    this.serialNumber = '',
    this.identifyingMarks = '',
    this.vehicleType = '',
    this.vehicleMakeModel = '',
    this.registrationNumber = '',
    this.modelYear = '',
    this.chassisNumber = '',
    this.engineNumber = '',
    required this.status,
    required this.isOfficiallyVerified,
    this.isFlagged = false,
    this.assignedOfficerId,
    this.assignedOfficerName,
    this.privateInvestigationNotes = '',
    this.recoveredPhotoUri,
    required this.latestPublicUpdate,
    required this.createdAt,
    required this.updatedAt,
    this.isDemoRecord = true,
  });

  PublicTheftAlert toPublicAlert() => PublicTheftAlert(
        caseId: caseId,
        category: category,
        itemTitle: itemTitle,
        color: itemColor,
        vehicleMakeModel: vehicleMakeModel,
        registrationNumber: registrationNumber,
        lastKnownArea: lastKnownArea,
        latitude: latitude,
        longitude: longitude,
        theftDateTimeDisplay: theftDateTimeDisplay,
        policeStation: policeStation,
        status: status,
        isOfficiallyVerified: isOfficiallyVerified,
        latestPublicUpdate: latestPublicUpdate,
        photoUri: photoUri,
        updatedAt: updatedAt,
        isDemoRecord: isDemoRecord,
      );

  TheftReportModel copyWith({
    TheftStatusStage? status,
    bool? isOfficiallyVerified,
    bool? isFlagged,
    String? assignedOfficerId,
    String? assignedOfficerName,
    String? privateInvestigationNotes,
    String? recoveredPhotoUri,
    String? latestPublicUpdate,
    int? updatedAt,
  }) =>
      TheftReportModel(
        caseId: caseId,
        victimUserId: victimUserId,
        victimFullNamePrivate: victimFullNamePrivate,
        victimPhonePrivate: victimPhonePrivate,
        altContactPrivate: altContactPrivate,
        cnicVerifiedDemo: cnicVerifiedDemo,
        submittedFromBorrowedDevice: submittedFromBorrowedDevice,
        category: category,
        itemTitle: itemTitle,
        theftDateTimeDisplay: theftDateTimeDisplay,
        lastKnownArea: lastKnownArea,
        lastKnownLandmarkPrivate: lastKnownLandmarkPrivate,
        latitude: latitude,
        longitude: longitude,
        incidentDescription: incidentDescription,
        photoUri: photoUri,
        evidenceNotes: evidenceNotes,
        witnessInfoPrivate: witnessInfoPrivate,
        policeStation: policeStation,
        existingFirNumber: existingFirNumber,
        mobileBrand: mobileBrand,
        mobileModel: mobileModel,
        itemColor: itemColor,
        imei1: imei1,
        imei2: imei2,
        simNumberPrivate: simNumberPrivate,
        serialNumber: serialNumber,
        identifyingMarks: identifyingMarks,
        vehicleType: vehicleType,
        vehicleMakeModel: vehicleMakeModel,
        registrationNumber: registrationNumber,
        modelYear: modelYear,
        chassisNumber: chassisNumber,
        engineNumber: engineNumber,
        status: status ?? this.status,
        isOfficiallyVerified: isOfficiallyVerified ?? this.isOfficiallyVerified,
        isFlagged: isFlagged ?? this.isFlagged,
        assignedOfficerId: assignedOfficerId ?? this.assignedOfficerId,
        assignedOfficerName: assignedOfficerName ?? this.assignedOfficerName,
        privateInvestigationNotes: privateInvestigationNotes ?? this.privateInvestigationNotes,
        recoveredPhotoUri: recoveredPhotoUri ?? this.recoveredPhotoUri,
        latestPublicUpdate: latestPublicUpdate ?? this.latestPublicUpdate,
        createdAt: createdAt,
        updatedAt: updatedAt ?? this.updatedAt,
        isDemoRecord: isDemoRecord,
      );

  Map<String, dynamic> toMap() => {
        'caseId': caseId,
        'victimUserId': victimUserId,
        'victimFullNamePrivate': victimFullNamePrivate,
        'victimPhonePrivate': victimPhonePrivate,
        'altContactPrivate': altContactPrivate,
        'cnicVerifiedDemo': cnicVerifiedDemo ? 1 : 0,
        'submittedFromBorrowedDevice': submittedFromBorrowedDevice ? 1 : 0,
        'category': category.name,
        'itemTitle': itemTitle,
        'theftDateTimeDisplay': theftDateTimeDisplay,
        'lastKnownArea': lastKnownArea,
        'lastKnownLandmarkPrivate': lastKnownLandmarkPrivate,
        'latitude': latitude,
        'longitude': longitude,
        'incidentDescription': incidentDescription,
        'photoUri': photoUri,
        'evidenceNotes': evidenceNotes,
        'witnessInfoPrivate': witnessInfoPrivate,
        'policeStation': policeStation,
        'existingFirNumber': existingFirNumber,
        'mobileBrand': mobileBrand,
        'mobileModel': mobileModel,
        'itemColor': itemColor,
        'imei1': imei1,
        'imei2': imei2,
        'simNumberPrivate': simNumberPrivate,
        'serialNumber': serialNumber,
        'identifyingMarks': identifyingMarks,
        'vehicleType': vehicleType,
        'vehicleMakeModel': vehicleMakeModel,
        'registrationNumber': registrationNumber,
        'modelYear': modelYear,
        'chassisNumber': chassisNumber,
        'engineNumber': engineNumber,
        'status': status.name,
        'isOfficiallyVerified': isOfficiallyVerified ? 1 : 0,
        'isFlagged': isFlagged ? 1 : 0,
        'assignedOfficerId': assignedOfficerId,
        'assignedOfficerName': assignedOfficerName,
        'privateInvestigationNotes': privateInvestigationNotes,
        'recoveredPhotoUri': recoveredPhotoUri,
        'latestPublicUpdate': latestPublicUpdate,
        'createdAt': createdAt,
        'updatedAt': updatedAt,
        'isDemoRecord': isDemoRecord ? 1 : 0,
      };

  factory TheftReportModel.fromMap(Map<String, dynamic> m) => TheftReportModel(
        caseId: m['caseId'] as String,
        victimUserId: m['victimUserId'] as String,
        victimFullNamePrivate: m['victimFullNamePrivate'] as String,
        victimPhonePrivate: m['victimPhonePrivate'] as String,
        altContactPrivate: (m['altContactPrivate'] as String?) ?? '',
        cnicVerifiedDemo: (m['cnicVerifiedDemo'] as int) == 1,
        submittedFromBorrowedDevice: (m['submittedFromBorrowedDevice'] as int) == 1,
        category: TheftCategory.fromName(m['category'] as String),
        itemTitle: m['itemTitle'] as String,
        theftDateTimeDisplay: m['theftDateTimeDisplay'] as String,
        lastKnownArea: m['lastKnownArea'] as String,
        lastKnownLandmarkPrivate: (m['lastKnownLandmarkPrivate'] as String?) ?? '',
        latitude: (m['latitude'] as num).toDouble(),
        longitude: (m['longitude'] as num).toDouble(),
        incidentDescription: m['incidentDescription'] as String,
        photoUri: m['photoUri'] as String?,
        evidenceNotes: (m['evidenceNotes'] as String?) ?? '',
        witnessInfoPrivate: (m['witnessInfoPrivate'] as String?) ?? '',
        policeStation: (m['policeStation'] as String?) ?? '',
        existingFirNumber: (m['existingFirNumber'] as String?) ?? '',
        mobileBrand: (m['mobileBrand'] as String?) ?? '',
        mobileModel: (m['mobileModel'] as String?) ?? '',
        itemColor: (m['itemColor'] as String?) ?? '',
        imei1: (m['imei1'] as String?) ?? '',
        imei2: (m['imei2'] as String?) ?? '',
        simNumberPrivate: (m['simNumberPrivate'] as String?) ?? '',
        serialNumber: (m['serialNumber'] as String?) ?? '',
        identifyingMarks: (m['identifyingMarks'] as String?) ?? '',
        vehicleType: (m['vehicleType'] as String?) ?? '',
        vehicleMakeModel: (m['vehicleMakeModel'] as String?) ?? '',
        registrationNumber: (m['registrationNumber'] as String?) ?? '',
        modelYear: (m['modelYear'] as String?) ?? '',
        chassisNumber: (m['chassisNumber'] as String?) ?? '',
        engineNumber: (m['engineNumber'] as String?) ?? '',
        status: TheftStatusStage.fromName(m['status'] as String),
        isOfficiallyVerified: (m['isOfficiallyVerified'] as int) == 1,
        isFlagged: (m['isFlagged'] as int) == 1,
        assignedOfficerId: m['assignedOfficerId'] as String?,
        assignedOfficerName: m['assignedOfficerName'] as String?,
        privateInvestigationNotes: (m['privateInvestigationNotes'] as String?) ?? '',
        recoveredPhotoUri: m['recoveredPhotoUri'] as String?,
        latestPublicUpdate: m['latestPublicUpdate'] as String,
        createdAt: m['createdAt'] as int,
        updatedAt: m['updatedAt'] as int,
        isDemoRecord: (m['isDemoRecord'] as int) == 1,
      );
}

// Privacy-safe public alert projection: NEVER exposes victim CNIC, phone, or exact address
class PublicTheftAlert {
  final String caseId;
  final TheftCategory category;
  final String itemTitle;
  final String color;
  final String vehicleMakeModel;
  final String registrationNumber;
  final String lastKnownArea;
  final double latitude;
  final double longitude;
  final String theftDateTimeDisplay;
  final String policeStation;
  final TheftStatusStage status;
  final bool isOfficiallyVerified;
  final String latestPublicUpdate;
  final String? photoUri;
  final int updatedAt;
  final bool isDemoRecord;

  const PublicTheftAlert({
    required this.caseId,
    required this.category,
    required this.itemTitle,
    required this.color,
    required this.vehicleMakeModel,
    required this.registrationNumber,
    required this.lastKnownArea,
    required this.latitude,
    required this.longitude,
    required this.theftDateTimeDisplay,
    required this.policeStation,
    required this.status,
    required this.isOfficiallyVerified,
    required this.latestPublicUpdate,
    this.photoUri,
    required this.updatedAt,
    required this.isDemoRecord,
  });
}

class TheftTimelineEntry {
  final int? id;
  final String caseId;
  final TheftStatusStage stage;
  final String note;
  final String actorDisplay;
  final bool isOfficialAction;
  final int timestamp;

  const TheftTimelineEntry({
    this.id,
    required this.caseId,
    required this.stage,
    required this.note,
    required this.actorDisplay,
    required this.isOfficialAction,
    required this.timestamp,
  });

  Map<String, dynamic> toMap() => {
        if (id != null) 'id': id,
        'caseId': caseId,
        'stage': stage.name,
        'note': note,
        'actorDisplay': actorDisplay,
        'isOfficialAction': isOfficialAction ? 1 : 0,
        'timestamp': timestamp,
      };

  factory TheftTimelineEntry.fromMap(Map<String, dynamic> m) => TheftTimelineEntry(
        id: m['id'] as int?,
        caseId: m['caseId'] as String,
        stage: TheftStatusStage.fromName(m['stage'] as String),
        note: m['note'] as String,
        actorDisplay: m['actorDisplay'] as String,
        isOfficialAction: (m['isOfficialAction'] as int) == 1,
        timestamp: m['timestamp'] as int,
      );
}

class SightingModel {
  final int? id;
  final String theftCaseId;
  final String reporterUserId;
  final String observedArea;
  final double latitude;
  final double longitude;
  final String observedDateTime;
  final String description;
  final String? photoUri;
  final SightingVerificationStatus verificationStatus;
  final String officerNote;
  final int createdAt;

  const SightingModel({
    this.id,
    required this.theftCaseId,
    required this.reporterUserId,
    required this.observedArea,
    required this.latitude,
    required this.longitude,
    required this.observedDateTime,
    required this.description,
    this.photoUri,
    required this.verificationStatus,
    this.officerNote = '',
    required this.createdAt,
  });

  Map<String, dynamic> toMap() => {
        if (id != null) 'id': id,
        'theftCaseId': theftCaseId,
        'reporterUserId': reporterUserId,
        'observedArea': observedArea,
        'latitude': latitude,
        'longitude': longitude,
        'observedDateTime': observedDateTime,
        'description': description,
        'photoUri': photoUri,
        'verificationStatus': verificationStatus.name,
        'officerNote': officerNote,
        'createdAt': createdAt,
      };

  factory SightingModel.fromMap(Map<String, dynamic> m) => SightingModel(
        id: m['id'] as int?,
        theftCaseId: m['theftCaseId'] as String,
        reporterUserId: m['reporterUserId'] as String,
        observedArea: m['observedArea'] as String,
        latitude: (m['latitude'] as num).toDouble(),
        longitude: (m['longitude'] as num).toDouble(),
        observedDateTime: m['observedDateTime'] as String,
        description: m['description'] as String,
        photoUri: m['photoUri'] as String?,
        verificationStatus: SightingVerificationStatus.fromName(m['verificationStatus'] as String),
        officerNote: (m['officerNote'] as String?) ?? '',
        createdAt: m['createdAt'] as int,
      );
}

class NotificationModel {
  final int? id;
  final String? targetUserId;
  final String title;
  final String message;
  final String categoryTag;
  final String? referenceId;
  final bool isRead;
  final int createdAt;

  const NotificationModel({
    this.id,
    this.targetUserId,
    required this.title,
    required this.message,
    required this.categoryTag,
    this.referenceId,
    this.isRead = false,
    required this.createdAt,
  });

  Map<String, dynamic> toMap() => {
        if (id != null) 'id': id,
        'targetUserId': targetUserId,
        'title': title,
        'message': message,
        'categoryTag': categoryTag,
        'referenceId': referenceId,
        'isRead': isRead ? 1 : 0,
        'createdAt': createdAt,
      };

  factory NotificationModel.fromMap(Map<String, dynamic> m) => NotificationModel(
        id: m['id'] as int?,
        targetUserId: m['targetUserId'] as String?,
        title: m['title'] as String,
        message: m['message'] as String,
        categoryTag: m['categoryTag'] as String,
        referenceId: m['referenceId'] as String?,
        isRead: (m['isRead'] as int) == 1,
        createdAt: m['createdAt'] as int,
      );
}

class AuditLogModel {
  final int? id;
  final String actorUserId;
  final String actorName;
  final UserRole actorRole;
  final String action;
  final String targetId;
  final String details;
  final int timestamp;

  const AuditLogModel({
    this.id,
    required this.actorUserId,
    required this.actorName,
    required this.actorRole,
    required this.action,
    required this.targetId,
    required this.details,
    required this.timestamp,
  });

  Map<String, dynamic> toMap() => {
        if (id != null) 'id': id,
        'actorUserId': actorUserId,
        'actorName': actorName,
        'actorRole': actorRole.name,
        'action': action,
        'targetId': targetId,
        'details': details,
        'timestamp': timestamp,
      };

  factory AuditLogModel.fromMap(Map<String, dynamic> m) => AuditLogModel(
        id: m['id'] as int?,
        actorUserId: m['actorUserId'] as String,
        actorName: m['actorName'] as String,
        actorRole: UserRole.fromName(m['actorRole'] as String),
        action: m['action'] as String,
        targetId: m['targetId'] as String,
        details: m['details'] as String,
        timestamp: m['timestamp'] as int,
      );
}

class AqiHourlyPoint {
  final String hourLabel;
  final int usAqi;
  final double pm25;

  const AqiHourlyPoint(this.hourLabel, this.usAqi, this.pm25);
}

class AqiSnapshot {
  final int usAqi;
  final int europeanAqi;
  final double pm25;
  final double pm10;
  final double temperatureC;
  final int humidityPercent;
  final String classification;
  final String healthRecommendation;
  final String lastUpdatedLabel;
  final bool isLiveApi;
  final List<AqiHourlyPoint> hourlyPoints;

  const AqiSnapshot({
    required this.usAqi,
    required this.europeanAqi,
    required this.pm25,
    required this.pm10,
    required this.temperatureC,
    required this.humidityPercent,
    required this.classification,
    required this.healthRecommendation,
    required this.lastUpdatedLabel,
    required this.isLiveApi,
    required this.hourlyPoints,
  });
}

class PoliceJurisdictionResult {
  final String stationName;
  final String circle;
  final String phone;
  final String detectedArea;
  final double distanceKm;
  final bool isLiveOnlineLookup;
  final List<String> nearbyOptions;

  const PoliceJurisdictionResult({
    required this.stationName,
    required this.circle,
    required this.phone,
    required this.detectedArea,
    required this.distanceKm,
    required this.isLiveOnlineLookup,
    required this.nearbyOptions,
  });
}
