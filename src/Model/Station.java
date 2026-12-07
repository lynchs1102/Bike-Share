package src.Model;

public class Station {
    private String StationID;
    private String stationName;
    private double latitude;
    private double longitude;
    private int totaldocks;
    private int avaliabledocks;
    private int avaliablebikes;
    private int totalTrips;

    public Station(String StationID, String StationName, double Latitude, double Longitude, 
            int totaldocks, int avaliabledocks, int avaliablebikes, int totalTrips){

            this.StationID = StationID;
            this.stationName = stationName;
            this.latitude = Latitude;
            this.longitude = Longitude;
            this.totaldocks = totaldocks;
            this.avaliabledocks = avaliabledocks;
            this.avaliablebikes = avaliablebikes;
            this.totalTrips = totalTrips;

            } 
    
            public String getSI(){
                return StationID;
            }
            public String GetStationName(){
                return stationName;
            }
            public double GetLatitude(){
                return latitude;
            }
            public double GetLongitute(){
                return longitude;
            }
            public int GetTotalDocks(){
                return totaldocks;
            }
            public int GetAvaliableDocks(){
                return avaliabledocks;
            }
            public int GetAvaliableBikes(){
                return avaliablebikes;
            }
            public int totalTrips(){
                return totalTrips;
            }
    }
