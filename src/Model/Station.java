package Model;

public class Station {
    private String StationID;
    private String stationName;
    private double latitude;
    private double longitude;
    private int totaldocks;
    private int avaliabledocks;
    private int avaliablebikes;
    private int totalTrips;

    // Additional tracking fields for graph degree, distance, and redistribution priority
    private int degreeConnections;
    private double totalDistanceKm;
    private double priorityScore;

    public Station(String StationID, String StationName, double Latitude, double Longitude,
                   int totaldocks, int avaliabledocks, int avaliablebikes, int totalTrips) {
        this.StationID = StationID;
        this.stationName = StationName;
        this.latitude = Latitude;
        this.longitude = Longitude;
        this.totaldocks = totaldocks;
        this.avaliabledocks = avaliabledocks;
        this.avaliablebikes = avaliablebikes;
        this.totalTrips = totalTrips;
    }

    public String getSI() { return StationID; }
    public String GetStationName() { return stationName; }
    public double GetLatitude() { return latitude; }
    public double GetLongitute() { return longitude; }
    public int GetTotalDocks() { return totaldocks; }
    public int GetAvaliableDocks() { return avaliabledocks; }
    public int GetAvaliableBikes() { return avaliablebikes; }
    public int totalTrips() { return totalTrips; }

    public void addTripAndDistance(double distKm) {
        this.totalTrips++;
        this.totalDistanceKm += distKm;
    }

    public double getAvgDistanceKm() {
        return totalTrips == 0 ? 0.0 : totalDistanceKm / totalTrips;
    }

    public int getDegreeConnections() { return degreeConnections; }
    public void incrementDegree() { this.degreeConnections++; }

    public double getPriorityScore() { return priorityScore; }
    public void setPriorityScore(double priorityScore) { this.priorityScore = priorityScore; }
}