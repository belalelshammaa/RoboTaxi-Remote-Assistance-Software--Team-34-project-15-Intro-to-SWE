package ras.dataaccess;

import ras.domain.Passenger;

public class PassengerDA extends BaseDA {

    public PassengerDA(DatabaseConnection database) { super(database); }

    public Passenger findPassenger(String passengerId) {
        return queryOne("SELECT * FROM Passenger WHERE passengerId = ?",
                rs -> new Passenger(rs.getString("passengerId"), rs.getString("fullName"), rs.getString("phone"),
                        rs.getString("preferredLanguage"), rs.getString("accessibilityNeeds")),
                passengerId);
    }
}
