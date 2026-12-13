import 'package:flutter/foundation.dart';
import 'package:intl/intl.dart';
import 'package:sqflite/sqflite.dart';
import '../data/bwp_database.dart';
import '../models/app_models.dart';
import '../services/aqi_service.dart';
import '../services/police_jurisdiction_service.dart';

class AppProvider extends ChangeNotifier {
  Database? _db;
  bool isInitialized = false;

  UserModel? currentUser;
  String? authError;

  List<UserModel> demoUsers = [];
  List<ComplaintModel> complaints = [];
  List<TheftReportModel> theftReports = [];
  List<SightingModel> sightings = [];
  List<NotificationModel> notifications = [];
  List<AuditLogModel> auditLogs = [];

  AqiSnapshot? aqiSnapshot;
  bool aqiLoading = true;

  PoliceJurisdictionResult? lastJurisdictionResult;
  bool resolvingJurisdiction = false;

  Future<void> init() async {
    _db = await BwpDatabase.instance();
    await _reloadAll();
    isInitialized = true;
    notifyListeners();
    refreshAqi();
  }

  Future<void> _reloadAll() async {
    final db = _db;
    if (db == null) return;
    final uRows = await db.query('users', orderBy: 'role ASC');
    demoUsers = uRows.map(UserModel.fromMap).toList();

    final cRows = await db.query('complaints', orderBy: 'updatedAt DESC');
    complaints = cRows.map(ComplaintModel.fromMap).toList();

    final tRows = await db.query('theft_reports', orderBy: 'updatedAt DESC');
    theftReports = tRows.map(TheftReportModel.fromMap).toList();

    final sRows = await db.query('sightings', orderBy: 'createdAt DESC');
    sightings = sRows.map(SightingModel.fromMap).toList();

    final nRows = await db.query('notifications', orderBy: 'createdAt DESC');
    notifications = nRows.map(NotificationModel.fromMap).toList();

    final aRows = await db.query('audit_logs', orderBy: 'timestamp DESC');
    auditLogs = aRows.map(AuditLogModel.fromMap).toList();
  }

  List<PublicTheftAlert> get publicAlerts =>
      theftReports.where((t) => !t.isFlagged).map((t) => t.toPublicAlert()).toList();

  List<NotificationModel> get visibleNotifications {
    final u = currentUser;
    if (u == null) return [];
    return notifications.where((n) {
      return n.targetUserId == null ||
          n.targetUserId == u.id ||
          u.role.isSuperAdmin ||
          u.role.isMunicipalStaff ||
          u.role.isPoliceStaff;
    }).toList();
  }

  int get unreadNotificationCount => visibleNotifications.where((n) => !n.isRead).length;

  int get totalComplaints => complaints.length;
  int get pendingComplaints => complaints.where((c) => c.status.isPending).length;
  int get underReviewComplaints => complaints.where((c) => c.status.isUnderReview).length;
  int get activeWorkComplaints => complaints.where((c) => c.status.isActiveWork).length;
  int get resolvedComplaints => complaints.where((c) => c.status.isResolved).length;
  int get activeTheftReports => theftReports.where((t) => t.status.isActiveCase && !t.isFlagged).length;

  void clearAuthError() {
    authError = null;
    notifyListeners();
  }

  Future<bool> login(String phone, String password) async {
    final db = _db;
    if (db == null) return false;
    final rows = await db.query(
      'users',
      where: 'phoneNumber = ? AND passwordHash = ?',
      whereArgs: [phone.trim(), password],
      limit: 1,
    );
    if (rows.isEmpty) {
      authError = 'Invalid mobile number or password.';
      notifyListeners();
      return false;
    }
    authError = null;
    currentUser = UserModel.fromMap(rows.first);
    await _logAudit(
      currentUser!,
      'USER_LOGIN',
      currentUser!.id,
      'Signed in as ${currentUser!.role.displayName}',
    );
    await _reloadAll();
    notifyListeners();
    return true;
  }

  Future<void> quickLogin(UserModel user) async {
    authError = null;
    currentUser = user;
    await _logAudit(
      user,
      'DEMO_QUICK_LOGIN',
      user.id,
      'Switched into demo role ${user.role.displayName}',
    );
    await _reloadAll();
    notifyListeners();
  }

  Future<bool> registerCitizen({
    required String fullName,
    required String cnic,
    required String phone,
    required String password,
  }) async {
    final db = _db;
    if (db == null) return false;
    final cleanPhone = phone.trim();
    final existing = await db.query('users', where: 'phoneNumber = ?', whereArgs: [cleanPhone]);
    if (existing.isNotEmpty) {
      authError = 'An account with this mobile number already exists.';
      notifyListeners();
      return false;
    }
    final digits = cnic.replaceAll(RegExp(r'\D'), '');
    final masked = digits.length >= 13
        ? '${digits.substring(0, 5)}-***${digits.substring(8, 12)}-${digits.substring(digits.length - 1)}'
        : '31202-***DEMO-1';
    final newUser = UserModel(
      id: 'usr_${DateTime.now().millisecondsSinceEpoch}',
      fullName: fullName.trim(),
      maskedCnic: masked,
      phoneNumber: cleanPhone,
      passwordHash: password,
      role: UserRole.citizen,
      departmentOrStation: 'Bahawalpur Citizen',
      publicDisplayName: 'Verified Citizen',
      createdAt: DateTime.now().millisecondsSinceEpoch,
    );
    await db.insert('users', newUser.toMap());
    currentUser = newUser;
    authError = null;
    await _logAudit(newUser, 'CITIZEN_REGISTER', newUser.id, 'Registered demo citizen with OTP simulation.');
    await _reloadAll();
    notifyListeners();
    return true;
  }

  void logout() {
    currentUser = null;
    notifyListeners();
  }

  Future<PoliceJurisdictionResult> resolvePoliceStationForPin(double lat, double lon) async {
    resolvingJurisdiction = true;
    notifyListeners();
    final res = await PoliceJurisdictionService.resolveForLocation(lat, lon);
    lastJurisdictionResult = res;
    resolvingJurisdiction = false;
    notifyListeners();
    return res;
  }

  Future<String> submitComplaint({
    required String title,
    required ComplaintCategory category,
    required String description,
    required String areaName,
    required double latitude,
    required double longitude,
    String? photoUri,
  }) async {
    final db = _db!;
    final user = currentUser!;
    final count = Sqflite.firstIntValue(await db.rawQuery('SELECT COUNT(*) FROM complaints')) ?? 0;
    final trackingId = 'BWP-CMP-${1001 + count}';
    final now = DateTime.now().millisecondsSinceEpoch;
    final entity = ComplaintModel(
      trackingId: trackingId,
      reporterUserId: user.id,
      title: title.trim(),
      category: category,
      description: description.trim(),
      areaName: areaName,
      latitude: latitude,
      longitude: longitude,
      status: ComplaintStatusStage.submitted,
      assignedDepartment: category.defaultDepartment,
      supervisorDisplayName: 'Pending Assignment',
      estimatedCompletionDate: 'Within 3–5 Days (Est.)',
      progressPercent: ComplaintStatusStage.submitted.defaultProgress,
      latestUpdate: 'Complaint submitted and queued for municipal intake review.',
      beforePhotoUri: photoUri,
      createdAt: now,
      updatedAt: now,
    );
    await db.insert('complaints', entity.toMap());
    await db.insert('complaint_timeline', {
      'trackingId': trackingId,
      'stage': ComplaintStatusStage.submitted.name,
      'note': 'Citizen complaint registered for $areaName (Identity kept private).',
      'actorDisplay': 'Citizen Portal (Private Identity)',
      'timestamp': now,
    });
    await db.insert('notifications', {
      'targetUserId': user.id,
      'title': 'Complaint Submitted: $trackingId',
      'message': '$title in $areaName logged for ${category.defaultDepartment}.',
      'categoryTag': 'CIVIC',
      'referenceId': trackingId,
      'isRead': 0,
      'createdAt': now,
    });
    await _logAudit(user, 'SUBMIT_COMPLAINT', trackingId, 'Submitted ${category.label} in $areaName');
    await _reloadAll();
    notifyListeners();
    return trackingId;
  }

  Future<void> updateComplaintStatus({
    required String trackingId,
    required ComplaintStatusStage newStage,
    required String department,
    required String supervisorName,
    String? estimatedDate,
    String? afterPhotoUri,
    required String updateNote,
  }) async {
    final db = _db!;
    final actor = currentUser!;
    if (!actor.role.isMunicipalStaff && !actor.role.isSuperAdmin) return;
    final existing = complaints.where((c) => c.trackingId == trackingId).firstOrNull;
    if (existing == null) return;
    final now = DateTime.now().millisecondsSinceEpoch;
    final dateStr = DateFormat('dd MMM yyyy').format(DateTime.now());
    final updated = existing.copyWith(
      status: newStage,
      assignedDepartment: department.trim().isEmpty ? existing.assignedDepartment : department.trim(),
      supervisorDisplayName: supervisorName.trim().isEmpty ? existing.supervisorDisplayName : supervisorName.trim(),
      workStartDate: existing.workStartDate ?? (newStage.stageNumber >= 6 ? dateStr : null),
      estimatedCompletionDate: estimatedDate ?? existing.estimatedCompletionDate,
      confirmedCompletionDate: newStage == ComplaintStatusStage.resolvedVerified
          ? '$dateStr (Confirmed)'
          : existing.confirmedCompletionDate,
      progressPercent: newStage.defaultProgress,
      latestUpdate: updateNote.trim().isEmpty ? 'Status updated to ${newStage.label}' : updateNote.trim(),
      afterPhotoUri: afterPhotoUri ?? existing.afterPhotoUri,
      updatedAt: now,
    );
    await db.update('complaints', updated.toMap(), where: 'trackingId = ?', whereArgs: [trackingId]);
    await db.insert('complaint_timeline', {
      'trackingId': trackingId,
      'stage': newStage.name,
      'note': updated.latestUpdate,
      'actorDisplay': actor.publicDisplayName,
      'timestamp': now,
    });
    await db.insert('notifications', {
      'targetUserId': existing.reporterUserId,
      'title': '${newStage.label}: $trackingId',
      'message': updated.latestUpdate,
      'categoryTag': 'CIVIC',
      'referenceId': trackingId,
      'isRead': 0,
      'createdAt': now,
    });
    await _logAudit(actor, 'UPDATE_COMPLAINT_${newStage.name}', trackingId, '${newStage.label} (${updated.progressPercent}%)');
    await _reloadAll();
    notifyListeners();
  }

  Future<List<ComplaintTimelineEntry>> getComplaintTimeline(String trackingId) async {
    final rows = await _db!.query(
      'complaint_timeline',
      where: 'trackingId = ?',
      whereArgs: [trackingId],
      orderBy: 'timestamp ASC',
    );
    return rows.map(ComplaintTimelineEntry.fromMap).toList();
  }

  Future<String> submitTheftReport(TheftReportModel draft) async {
    final db = _db!;
    final victim = currentUser!;
    final count = Sqflite.firstIntValue(await db.rawQuery('SELECT COUNT(*) FROM theft_reports')) ?? 0;
    final caseId = 'BWP-TH-${(1 + count).toString().padLeft(4, '0')}';
    final now = DateTime.now().millisecondsSinceEpoch;
    final toSave = TheftReportModel(
      caseId: caseId,
      victimUserId: victim.id,
      victimFullNamePrivate: victim.fullName,
      victimPhonePrivate: victim.phoneNumber,
      altContactPrivate: draft.altContactPrivate,
      cnicVerifiedDemo: draft.cnicVerifiedDemo,
      submittedFromBorrowedDevice: draft.submittedFromBorrowedDevice,
      category: draft.category,
      itemTitle: draft.itemTitle,
      theftDateTimeDisplay: draft.theftDateTimeDisplay,
      lastKnownArea: draft.lastKnownArea,
      lastKnownLandmarkPrivate: draft.lastKnownLandmarkPrivate,
      latitude: draft.latitude,
      longitude: draft.longitude,
      incidentDescription: draft.incidentDescription,
      photoUri: draft.photoUri,
      evidenceNotes: draft.evidenceNotes,
      witnessInfoPrivate: draft.witnessInfoPrivate,
      policeStation: draft.policeStation,
      existingFirNumber: draft.existingFirNumber,
      mobileBrand: draft.mobileBrand,
      mobileModel: draft.mobileModel,
      itemColor: draft.itemColor,
      imei1: draft.imei1,
      imei2: draft.imei2,
      simNumberPrivate: draft.simNumberPrivate,
      serialNumber: draft.serialNumber,
      identifyingMarks: draft.identifyingMarks,
      vehicleType: draft.vehicleType,
      vehicleMakeModel: draft.vehicleMakeModel,
      registrationNumber: draft.registrationNumber,
      modelYear: draft.modelYear,
      chassisNumber: draft.chassisNumber,
      engineNumber: draft.engineNumber,
      status: TheftStatusStage.awaitingVerification,
      isOfficiallyVerified: false,
      latestPublicUpdate: 'Citizen-submitted report routed to ${draft.policeStation} — awaiting verification (not an official FIR).',
      createdAt: now,
      updatedAt: now,
    );
    await db.insert('theft_reports', toSave.toMap());
    await db.insert('theft_timeline', {
      'caseId': caseId,
      'stage': TheftStatusStage.reportSubmitted.name,
      'note': toSave.submittedFromBorrowedDevice
          ? 'Submitted from a borrowed device. Ownership bound strictly to victim account.'
          : 'Stolen property report submitted by victim.',
      'actorDisplay': 'Victim Account (Identity Protected)',
      'isOfficialAction': 0,
      'timestamp': now,
    });
    await db.insert('theft_timeline', {
      'caseId': caseId,
      'stage': TheftStatusStage.awaitingVerification.name,
      'note': 'Auto-routed to ${toSave.policeStation} for jurisdiction verification.',
      'actorDisplay': 'Safety Intake System',
      'isOfficialAction': 0,
      'timestamp': now + 500,
    });
    await db.insert('notifications', {
      'targetUserId': victim.id,
      'title': 'Theft Report Submitted: $caseId',
      'message': '${toSave.itemTitle} routed to ${toSave.policeStation}.',
      'categoryTag': 'THEFT',
      'referenceId': caseId,
      'isRead': 0,
      'createdAt': now,
    });
    await _logAudit(victim, 'SUBMIT_THEFT_REPORT', caseId, '${toSave.category.label} -> ${toSave.policeStation}');
    await _reloadAll();
    notifyListeners();
    return caseId;
  }

  Future<void> updateTheftByPolice({
    required String caseId,
    required TheftStatusStage newStage,
    required bool verified,
    required bool flagged,
    String? assignedOfficerId,
    String? assignedOfficerName,
    required String privateNote,
    required String publicUpdate,
    String? recoveredPhotoUri,
  }) async {
    final db = _db!;
    final actor = currentUser!;
    if (!actor.role.isPoliceStaff && !actor.role.isSuperAdmin) return;
    final existing = theftReports.where((r) => r.caseId == caseId).firstOrNull;
    if (existing == null) return;
    final now = DateTime.now().millisecondsSinceEpoch;
    final updated = existing.copyWith(
      status: newStage,
      isOfficiallyVerified: verified || existing.isOfficiallyVerified,
      isFlagged: flagged,
      assignedOfficerId: assignedOfficerId ?? existing.assignedOfficerId,
      assignedOfficerName: assignedOfficerName ?? existing.assignedOfficerName,
      privateInvestigationNotes: privateNote.trim().isEmpty ? existing.privateInvestigationNotes : privateNote.trim(),
      recoveredPhotoUri: recoveredPhotoUri ?? existing.recoveredPhotoUri,
      latestPublicUpdate: publicUpdate.trim().isEmpty ? 'Updated to ${newStage.label} by authorized police unit.' : publicUpdate.trim(),
      updatedAt: now,
    );
    await db.update('theft_reports', updated.toMap(), where: 'caseId = ?', whereArgs: [caseId]);
    await db.insert('theft_timeline', {
      'caseId': caseId,
      'stage': newStage.name,
      'note': updated.latestPublicUpdate,
      'actorDisplay': actor.publicDisplayName,
      'isOfficialAction': 1,
      'timestamp': now,
    });
    await db.insert('notifications', {
      'targetUserId': existing.victimUserId,
      'title': '${newStage.label}: $caseId',
      'message': updated.latestPublicUpdate,
      'categoryTag': 'THEFT',
      'referenceId': caseId,
      'isRead': 0,
      'createdAt': now,
    });
    if (newStage == TheftStatusStage.verified && !existing.isOfficiallyVerified && !flagged) {
      await db.insert('notifications', {
        'targetUserId': null,
        'title': 'STOLEN ${existing.category.label.toUpperCase()} ALERT — ${existing.lastKnownArea}',
        'message': '${existing.itemTitle} ($caseId) verified. Do not confront; report sightings safely.',
        'categoryTag': 'ALERT',
        'referenceId': caseId,
        'isRead': 0,
        'createdAt': now + 100,
      });
    }
    await _logAudit(actor, 'POLICE_UPDATE_${newStage.name}', caseId, 'Verified=${updated.isOfficiallyVerified}, Flagged=$flagged');
    await _reloadAll();
    notifyListeners();
  }

  Future<List<TheftTimelineEntry>> getTheftTimeline(String caseId) async {
    final rows = await _db!.query(
      'theft_timeline',
      where: 'caseId = ?',
      whereArgs: [caseId],
      orderBy: 'timestamp ASC',
    );
    return rows.map(TheftTimelineEntry.fromMap).toList();
  }

  Future<void> submitSighting({
    required String theftCaseId,
    required String observedArea,
    required double latitude,
    required double longitude,
    required String observedDateTime,
    required String description,
    String? photoUri,
  }) async {
    final db = _db!;
    final user = currentUser!;
    final now = DateTime.now().millisecondsSinceEpoch;
    final model = SightingModel(
      theftCaseId: theftCaseId,
      reporterUserId: user.id,
      observedArea: observedArea,
      latitude: latitude,
      longitude: longitude,
      observedDateTime: observedDateTime,
      description: description.trim(),
      photoUri: photoUri,
      verificationStatus: SightingVerificationStatus.pendingReview,
      createdAt: now,
    );
    await db.insert('sightings', model.toMap());
    await db.insert('notifications', {
      'targetUserId': null,
      'title': 'Sighting Routed to Police: $theftCaseId',
      'message': 'Citizen sighting near $observedArea submitted for officer verification.',
      'categoryTag': 'THEFT',
      'referenceId': theftCaseId,
      'isRead': 0,
      'createdAt': now,
    });
    await _logAudit(user, 'SUBMIT_SIGHTING', theftCaseId, 'Sighting near $observedArea sent to officers.');
    await _reloadAll();
    notifyListeners();
  }

  Future<void> reviewSighting({
    required int sightingId,
    required SightingVerificationStatus status,
    required String officerNote,
  }) async {
    final db = _db!;
    final actor = currentUser!;
    if (!actor.role.isPoliceStaff && !actor.role.isSuperAdmin) return;
    await db.update(
      'sightings',
      {'verificationStatus': status.name, 'officerNote': officerNote.trim()},
      where: 'id = ?',
      whereArgs: [sightingId],
    );
    await _logAudit(actor, 'REVIEW_SIGHTING', sightingId.toString(), 'Marked ${status.label}');
    await _reloadAll();
    notifyListeners();
  }

  Future<void> markNotificationRead(int id) async {
    await _db?.update('notifications', {'isRead': 1}, where: 'id = ?', whereArgs: [id]);
    await _reloadAll();
    notifyListeners();
  }

  Future<void> markAllNotificationsRead() async {
    await _db?.update('notifications', {'isRead': 1});
    await _reloadAll();
    notifyListeners();
  }

  Future<void> refreshAqi() async {
    aqiLoading = true;
    notifyListeners();
    aqiSnapshot = await AqiService.fetchBahawalpurAqi();
    aqiLoading = false;
    notifyListeners();
  }

  Future<void> _logAudit(UserModel actor, String action, String targetId, String details) async {
    await _db?.insert(
      'audit_logs',
      AuditLogModel(
        actorUserId: actor.id,
        actorName: actor.fullName,
        actorRole: actor.role,
        action: action,
        targetId: targetId,
        details: details,
        timestamp: DateTime.now().millisecondsSinceEpoch,
      ).toMap(),
    );
  }
}
