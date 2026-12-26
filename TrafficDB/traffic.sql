-- Classroom examples. The identifiers, amounts and histories are fictional.
-- A text key preserves prefixes and leading zeroes.
CREATE TABLE Driver (
    LicenseNo VARCHAR(6) PRIMARY KEY,
    DriverName VARCHAR(50) NOT NULL,
    Age INTEGER NOT NULL CHECK (Age > 0),
    LicenseType VARCHAR(20) NOT NULL,
    ViolationCount INTEGER NOT NULL CHECK (ViolationCount >= 0)
);

-- The amount has three fractional digits. A violation has one unique code.
CREATE TABLE Violation (
    ViolationCode VARCHAR(3) PRIMARY KEY,
    Description VARCHAR(80) NOT NULL,
    BaseFine DECIMAL(10,3) NOT NULL CHECK (BaseFine >= 0),
    BasePoints INTEGER NOT NULL CHECK (BasePoints BETWEEN 0 AND 1000)
);

-- Counts on both sides of each history threshold.
INSERT INTO Driver VALUES
    ('OM1001', 'Salim Al Hadi', 24, 'Light', 0),
    ('OM1002', 'Maha Al Noor', 32, 'Light', 1),
    ('OM1003', 'Yusuf Al Ali', 45, 'Heavy', 2),
    ('OM1004', 'Huda Al Saif', 29, 'Light', 3),
    ('OM1005', 'Amir Al Sadi', 37, 'Heavy', 4),
    ('OM1006', 'Reem Al Badi', 41, 'Light', 5);

-- Five codes let the same driver be tested against different base points.
INSERT INTO Violation VALUES
    ('V01', 'Parking violation', 10.000, 2),
    ('V02', 'Seat belt violation', 15.000, 3),
    ('V03', 'Phone use while driving', 25.000, 4),
    ('V04', 'Speeding', 40.000, 6),
    ('V05', 'Crossing a red light', 50.000, 7);
