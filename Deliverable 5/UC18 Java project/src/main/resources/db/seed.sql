INSERT INTO Passenger VALUES
    ('PAS-301', 'Salma H.', '010 0000 0301', 'English', 'Wheelchair access required'),
    ('PAS-302', 'Omar S.',  '010 0000 0302', 'Arabic',  NULL),
    ('PAS-303', 'Nour K.',  '010 0000 0303', 'Arabic',  NULL);

INSERT INTO Vehicle VALUES
    ('RT-017', 'City EV',            'WAITING_FOR_ASSISTANCE', 18240.5, '30.0100000,31.4300000', 1),
    ('RT-031', 'City EV',            'WAITING_FOR_ASSISTANCE',  9120.0, '30.0650000,31.4900000', 0),
    ('RT-022', 'City EV',            'AVAILABLE',              14011.8, '30.0125000,31.4350000', 0),
    ('RT-034', 'City EV Accessible', 'AVAILABLE',              11873.2, '30.0107100,31.4454350', 1),
    ('RT-008', 'City EV',            'ON_TRIP',                20455.1, '30.0200000,31.4400000', 0);

INSERT INTO Trip (tripId, passengerId, vehicleId, pickupLocation, dropoffLocation, startTime, endTime, distanceKm, fareAmount, status, audioRecordingConsent) VALUES
    ('TRP-88104', 'PAS-303', 'RT-008', 'Point 90 Mall',      'Cairo Festival City', '2026-12-25T16:05:00', '2026-12-25T16:24:00', 8.4,  98, 'COMPLETED',   0),
    ('TRP-88210', 'PAS-301', 'RT-017', 'Fifth Settlement',   'New Cairo Hospital',  '2026-12-25T18:21:00', NULL,                  6.2, 145, 'IN_PROGRESS', 1),
    ('TRP-88236', 'PAS-302', 'RT-031', 'First Settlement',   'Police Academy',      '2026-12-25T17:24:00', NULL,                  4.9,  96, 'IN_PROGRESS', 0);

INSERT INTO Refund VALUES
    ('REF-9041', 'TRP-88104', 12, 'Fare corrected after a detour', '2026-12-25T16:40:00', 'ISSUED');

INSERT INTO MapLocation VALUES
    ('LOC-01', '30.0100000,31.4300000', 3, 1, '2026-12-21T09:00:00', 'South 90th St',               0),
    ('LOC-02', '30.0107100,31.4309350', 0, 0, NULL,                  'Gate 3, South 90th St',       1),
    ('LOC-03', '30.0111150,31.4317660', 0, 0, NULL,                  'East entrance, main entrance', 1),
    ('LOC-04', '30.0650000,31.4900000', 1, 0, NULL,                  'North Teseen',                0),
    ('LOC-05', '30.0654500,31.4903600', 0, 0, NULL,                  'North lobby, office tower',   1);

INSERT INTO AssistanceRequest VALUES
    ('REQ-24117', 'TRP-88210', 'LOC-01', 'ROAD_CLOSURE',     'P1', 0.41, '2026-12-25T18:38:10', '2026-12-25T18:38:21', NULL, 'SAFE_STOP', 1, 180, 0),
    ('REQ-24121', 'TRP-88236', 'LOC-04', 'MECHANICAL_FAULT', 'P3', 0.55, '2026-12-25T17:38:40', '2026-12-25T17:38:58', NULL, 'SAFE_STOP', 0, 210, 0);

INSERT INTO SafetyIncident VALUES
    ('INC-073', 'REQ-24117', 'MINOR', 'Vehicle stopped in a live lane next to a closed road.', '2026-12-25T18:38:10', 0, 'OPEN', NULL);

INSERT INTO Recording VALUES
    ('REC-5120', 'REQ-24117', 'recordings/2026/12/REC-5120.mp4', 1, 1, '2026-12-25T18:38:21', '2027-01-24T18:38:21', 0, NULL, 0),
    ('REC-5124', 'REQ-24121', 'recordings/2026/12/REC-5124.mp4', 0, 1, '2026-12-25T17:38:58', '2027-01-24T17:38:58', 0, NULL, 0);
