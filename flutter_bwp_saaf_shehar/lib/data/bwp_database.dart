import 'package:path/path.dart' as p;
import 'package:sqflite/sqflite.dart';
import '../models/app_models.dart';
import 'demo_seed.dart';

class BwpDatabase {
  static Database? _db;

  static Future<Database> instance() async {
    if (_db != null) return _db!;
    final dbPath = await getDatabasesPath();
    final fullPath = p.join(dbPath, 'bwp_saaf_shehar_flutter.db');
    _db = await openDatabase(
      fullPath,
      version: 1,
      onCreate: (db, version) async {
        await db.execute('''
          CREATE TABLE users (
            id TEXT PRIMARY KEY,
            fullName TEXT NOT NULL,
            maskedCnic TEXT NOT NULL,
            phoneNumber TEXT NOT NULL,
            passwordHash TEXT NOT NULL,
            role TEXT NOT NULL,
            departmentOrStation TEXT NOT NULL,
            publicDisplayName TEXT NOT NULL,
            isDemoAccount INTEGER NOT NULL,
            createdAt INTEGER NOT NULL
          )
        ''');

        await db.execute('''
          CREATE TABLE complaints (
            trackingId TEXT PRIMARY KEY,
            reporterUserId TEXT NOT NULL,
            title TEXT NOT NULL,
            category TEXT NOT NULL,
            description TEXT NOT NULL,
            areaName TEXT NOT NULL,
            latitude REAL NOT NULL,
            longitude REAL NOT NULL,
            status TEXT NOT NULL,
            assignedDepartment TEXT NOT NULL,
            supervisorDisplayName TEXT NOT NULL,
            workStartDate TEXT,
            estimatedCompletionDate TEXT,
            confirmedCompletionDate TEXT,
            progressPercent INTEGER NOT NULL,
            latestUpdate TEXT NOT NULL,
            beforePhotoUri TEXT,
            afterPhotoUri TEXT,
            createdAt INTEGER NOT NULL,
            updatedAt INTEGER NOT NULL,
            isDemoRecord INTEGER NOT NULL
          )
        ''');

        await db.execute('''
          CREATE TABLE complaint_timeline (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            trackingId TEXT NOT NULL,
            stage TEXT NOT NULL,
            note TEXT NOT NULL,
            actorDisplay TEXT NOT NULL,
            timestamp INTEGER NOT NULL
          )
        ''');

        await db.execute('''
          CREATE TABLE theft_reports (
            caseId TEXT PRIMARY KEY,
            victimUserId TEXT NOT NULL,
            victimFullNamePrivate TEXT NOT NULL,
            victimPhonePrivate TEXT NOT NULL,
            altContactPrivate TEXT,
            cnicVerifiedDemo INTEGER NOT NULL,
            submittedFromBorrowedDevice INTEGER NOT NULL,
            category TEXT NOT NULL,
            itemTitle TEXT NOT NULL,
            theftDateTimeDisplay TEXT NOT NULL,
            lastKnownArea TEXT NOT NULL,
            lastKnownLandmarkPrivate TEXT,
            latitude REAL NOT NULL,
            longitude REAL NOT NULL,
            incidentDescription TEXT NOT NULL,
            photoUri TEXT,
            evidenceNotes TEXT,
            witnessInfoPrivate TEXT,
            policeStation TEXT,
            existingFirNumber TEXT,
            mobileBrand TEXT,
            mobileModel TEXT,
            itemColor TEXT,
            imei1 TEXT,
            imei2 TEXT,
            simNumberPrivate TEXT,
            serialNumber TEXT,
            identifyingMarks TEXT,
            vehicleType TEXT,
            vehicleMakeModel TEXT,
            registrationNumber TEXT,
            modelYear TEXT,
            chassisNumber TEXT,
            engineNumber TEXT,
            status TEXT NOT NULL,
            isOfficiallyVerified INTEGER NOT NULL,
            isFlagged INTEGER NOT NULL,
            assignedOfficerId TEXT,
            assignedOfficerName TEXT,
            privateInvestigationNotes TEXT,
            recoveredPhotoUri TEXT,
            latestPublicUpdate TEXT NOT NULL,
            createdAt INTEGER NOT NULL,
            updatedAt INTEGER NOT NULL,
            isDemoRecord INTEGER NOT NULL
          )
        ''');

        await db.execute('''
          CREATE TABLE theft_timeline (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            caseId TEXT NOT NULL,
            stage TEXT NOT NULL,
            note TEXT NOT NULL,
            actorDisplay TEXT NOT NULL,
            isOfficialAction INTEGER NOT NULL,
            timestamp INTEGER NOT NULL
          )
        ''');

        await db.execute('''
          CREATE TABLE sightings (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            theftCaseId TEXT NOT NULL,
            reporterUserId TEXT NOT NULL,
            observedArea TEXT NOT NULL,
            latitude REAL NOT NULL,
            longitude REAL NOT NULL,
            observedDateTime TEXT NOT NULL,
            description TEXT NOT NULL,
            photoUri TEXT,
            verificationStatus TEXT NOT NULL,
            officerNote TEXT,
            createdAt INTEGER NOT NULL
          )
        ''');

        await db.execute('''
          CREATE TABLE notifications (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            targetUserId TEXT,
            title TEXT NOT NULL,
            message TEXT NOT NULL,
            categoryTag TEXT NOT NULL,
            referenceId TEXT,
            isRead INTEGER NOT NULL,
            createdAt INTEGER NOT NULL
          )
        ''');

        await db.execute('''
          CREATE TABLE audit_logs (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            actorUserId TEXT NOT NULL,
            actorName TEXT NOT NULL,
            actorRole TEXT NOT NULL,
            action TEXT NOT NULL,
            targetId TEXT NOT NULL,
            details TEXT NOT NULL,
            timestamp INTEGER NOT NULL
          )
        ''');
      },
    );

    await _seedIfEmpty(_db!);
    return _db!;
  }

  static Future<void> _seedIfEmpty(Database db) async {
    final existing = Sqflite.firstIntValue(await db.rawQuery('SELECT COUNT(*) FROM users')) ?? 0;
    if (existing > 0) return;

    final batch = db.batch();
    for (final u in DemoSeedData.users()) {
      batch.insert('users', u.toMap(), conflictAlgorithm: ConflictAlgorithm.replace);
    }
    for (final c in DemoSeedData.complaints()) {
      batch.insert('complaints', c.toMap(), conflictAlgorithm: ConflictAlgorithm.replace);
      batch.insert('complaint_timeline', {
        'trackingId': c.trackingId,
        'stage': ComplaintStatusStage.submitted.name,
        'note': 'Citizen complaint registered with location pin in ${c.areaName}.',
        'actorDisplay': 'Citizen Portal (Private Identity)',
        'timestamp': c.createdAt,
      });
      if (c.status.stageNumber >= 6) {
        batch.insert('complaint_timeline', {
          'trackingId': c.trackingId,
          'stage': c.status.name,
          'note': c.latestUpdate,
          'actorDisplay': c.supervisorDisplayName,
          'timestamp': c.updatedAt,
        });
      }
    }
    for (final t in DemoSeedData.theftReports()) {
      batch.insert('theft_reports', t.toMap(), conflictAlgorithm: ConflictAlgorithm.replace);
      batch.insert('theft_timeline', {
        'caseId': t.caseId,
        'stage': TheftStatusStage.reportSubmitted.name,
        'note': t.submittedFromBorrowedDevice
            ? 'Report submitted securely from a borrowed device under victim\'s account.'
            : 'Citizen theft report submitted.',
        'actorDisplay': 'Victim Account (Identity Protected)',
        'isOfficialAction': 0,
        'timestamp': t.createdAt,
      });
      if (t.isOfficiallyVerified) {
        batch.insert('theft_timeline', {
          'caseId': t.caseId,
          'stage': t.status.name,
          'note': t.latestPublicUpdate,
          'actorDisplay': t.assignedOfficerName ?? 'DSP B. Abbasi (Police Admin)',
          'isOfficialAction': 1,
          'timestamp': t.updatedAt,
        });
      }
    }
    for (final s in DemoSeedData.sightings()) {
      batch.insert('sightings', s.toMap());
    }
    for (final n in DemoSeedData.notifications()) {
      batch.insert('notifications', n.toMap());
    }
    for (final a in DemoSeedData.auditLogs()) {
      batch.insert('audit_logs', a.toMap());
    }
    await batch.commit(noResult: true);
  }
}
