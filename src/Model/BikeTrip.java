package Model;

public class BikeTrip {
    private int TripID;
    private int ToT;
    private String StartTime;
    private String EndTime;
    private String StartStationID;
    private String StartStationName;
    private String EndStationID;
    private String EndStationName;
    private String BikeID;
    private String MemberType;

    public BikeTrip(int TripID, int TOT, String StartTime, String EndTime,
                    String StartStationID, String EndStationID, String EndStationName,
                    String StartStationName, String BikeID, String MemberType) {
        this.TripID = TripID;
        this.ToT = TOT;
        this.StartTime = StartTime;
        this.EndTime = EndTime;
        this.StartStationID = StartStationID;
        this.EndStationID = EndStationID;
        this.StartStationName = StartStationName;
        this.EndStationName = EndStationName;
        this.BikeID = BikeID;
        this.MemberType = MemberType;
    }

    public int GetTripID() { return TripID; }
    public int GetTot() { return ToT; }
    public String GetST() { return StartTime; }
    public String GetET() { return EndTime; }
    public String GetSSI() { return StartStationID; }
    public String GetESI() { return EndStationID; }
    public String getBikeID() { return BikeID; }
    public String MT() { return MemberType; }

    public String getStartStationName() { return StartStationName; }
    public String getEndStationName() { return EndStationName; }
}