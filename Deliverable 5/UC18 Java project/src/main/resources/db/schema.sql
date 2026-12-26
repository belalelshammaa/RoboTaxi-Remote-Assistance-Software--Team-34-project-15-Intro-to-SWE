CREATE TABLE Passenger (
    passengerId         TEXT PRIMARY KEY,
    fullName            TEXT NOT NULL,
    phone               TEXT,
    preferredLanguage   TEXT NOT NULL DEFAULT 'Arabic',
    accessibilityNeeds  TEXT
);

CREATE TABLE Vehicle (
    vehicleId               TEXT PRIMARY KEY,
    model                   TEXT NOT NULL,
    status                  TEXT NOT NULL,
    odometerKm              REAL NOT NULL,
    currentCoordinates      TEXT NOT NULL,
    isWheelchairAccessible  INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE Trip (
    tripId                      TEXT PRIMARY KEY,
    passengerId                 TEXT NOT NULL REFERENCES Passenger(passengerId),
    vehicleId                   TEXT NOT NULL REFERENCES Vehicle(vehicleId),
    pickupLocation              TEXT NOT NULL,
    dropoffLocation             TEXT NOT NULL,
    startTime                   TEXT,
    endTime                     TEXT,
    distanceKm                  REAL NOT NULL DEFAULT 0,
    fareAmount                  REAL NOT NULL DEFAULT 0,
    status                      TEXT NOT NULL,
    accessibleDropoffConfirmed  INTEGER NOT NULL DEFAULT 0,
    audioRecordingConsent       INTEGER NOT NULL DEFAULT 0,
    interruptionReason          TEXT,
    earlyDropoffLocation        TEXT,
    replacementEtaMinutes       INTEGER,
    cxEscalationId              TEXT,
    replacementTripId           TEXT REFERENCES Trip(tripId)
);

CREATE TABLE Refund (
    refundId  TEXT PRIMARY KEY,
    tripId    TEXT NOT NULL UNIQUE REFERENCES Trip(tripId),
    amount    REAL NOT NULL,
    reason    TEXT NOT NULL,
    issuedAt  TEXT NOT NULL,
    status    TEXT NOT NULL
);

CREATE TABLE MapLocation (
    locationId            TEXT PRIMARY KEY,
    coordinates           TEXT NOT NULL,
    requestCountInWindow  INTEGER NOT NULL DEFAULT 0,
    isFlaggedForMapping   INTEGER NOT NULL DEFAULT 0,
    lastFlaggedAt         TEXT,
    locationName          TEXT NOT NULL,
    isSafeStopPoint       INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE AssistanceRequest (
    requestId           TEXT PRIMARY KEY,
    tripId              TEXT REFERENCES Trip(tripId),
    locationId          TEXT NOT NULL REFERENCES MapLocation(locationId),
    problemType         TEXT NOT NULL,
    priorityLevel       TEXT NOT NULL,
    confidenceScore     REAL NOT NULL,
    raisedAt            TEXT NOT NULL,
    assignedAt          TEXT,
    resolvedAt          TEXT,
    status              TEXT NOT NULL,
    isDangerousStop     INTEGER NOT NULL DEFAULT 0,
    videoDelayMs        INTEGER NOT NULL DEFAULT 0,
    pathDrawingBlocked  INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE SafetyIncident (
    incidentId               TEXT PRIMARY KEY,
    requestId                TEXT NOT NULL UNIQUE REFERENCES AssistanceRequest(requestId),
    severity                 TEXT NOT NULL,
    description              TEXT NOT NULL,
    occurredAt               TEXT NOT NULL,
    emergencyServicesCalled  INTEGER NOT NULL DEFAULT 0,
    reviewStatus             TEXT NOT NULL,
    reviewNotes              TEXT
);

CREATE TABLE Recording (
    recordingId             TEXT PRIMARY KEY,
    requestId               TEXT NOT NULL UNIQUE REFERENCES AssistanceRequest(requestId),
    videoStreamUri          TEXT NOT NULL,
    hasCabinAudio           INTEGER NOT NULL DEFAULT 0,
    visibleNoticeDisplayed  INTEGER NOT NULL DEFAULT 0,
    createdAt               TEXT NOT NULL,
    expiryDate              TEXT NOT NULL,
    legalHold               INTEGER NOT NULL DEFAULT 0,
    legalHoldReason         TEXT,
    isDeleted               INTEGER NOT NULL DEFAULT 0
);
