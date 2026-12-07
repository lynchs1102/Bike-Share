package service;

import Model.BikeTrip;
import Model.Station;
import ds.CustomHashTable;
import ds.SinglyLinkedList;
import ds.StationGraph;

import java.io.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DatasetManager {
    private static final DateTimeFormatter[] FMTS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("M/d/yyyy H:mm"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    };

    private final CustomHashTable<String, Station> stations = new CustomHashTable<>(512);
    private final StationGraph graph = new StationGraph(512);
    private final SinglyLinkedList<BikeTrip> trips = new SinglyLinkedList<>();

    public int importCsv(File file) throws IOException {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            if (br.readLine() == null) return 0;
            int nextId = trips.size() + 1;
            String line;
            while ((line = br.readLine()) != null) {
                String[] c = splitCsv(line);
                if (c.length < 9) continue;

                int tot;
                String st, et, ssi, ssn, esi, esn, bikeId, mt;
                double sLat = 38.9072, sLon = -77.0369, eLat = 38.9072, eLon = -77.0369;

                if (c.length >= 13 && !c[0].trim().matches("\\d+")) {
                    st = c[2].trim();
                    et = c[3].trim();
                    LocalDateTime d1 = parseDt(st), d2 = parseDt(et);
                    if (d1 == null || d2 == null) continue;
                    tot = (int) Math.max(0, Duration.between(d1, d2).getSeconds());
                    if (tot < 60) continue;
                    ssn = c[4].trim();
                    ssi = c[5].trim();
                    esn = c[6].trim();
                    esi = c[7].trim();
                    sLat = parseDbl(c[8], 38.9072);
                    sLon = parseDbl(c[9], -77.0369);
                    eLat = parseDbl(c[10], 38.9072);
                    eLon = parseDbl(c[11], -77.0369);
                    bikeId = c[0].trim();
                    mt = c[12].trim();
                } else {
                    st = c[1].trim();
                    et = c[2].trim();
                    LocalDateTime d1 = parseDt(st), d2 = parseDt(et);
                    if (d1 == null || d2 == null) continue;
                    tot = parseTot(c[0].trim(), d1, d2);
                    if (tot < 60) continue;
                    ssi = c[3].trim();
                    ssn = c[4].trim();
                    esi = c[5].trim();
                    esn = c[6].trim();
                    bikeId = c[7].trim();
                    mt = c[8].trim();
                }

                if (ssn.toLowerCase().contains("test") || esn.toLowerCase().contains("test")) continue;

                Station sA = ensureStation(ssi, ssn, sLat, sLon);
                Station sB = ensureStation(esi, esn, eLat, eLon);
                double distKm = haversineKm(sA.GetLatitude(), sA.GetLongitute(), sB.GetLatitude(), sB.GetLongitute());

                sA.addTripAndDistance(distKm);
                if (!ssi.equals(esi)) sB.addTripAndDistance(distKm);

                graph.getOrAddStation(sA);
                graph.getOrAddStation(sB);
                graph.recordRoute(ssi, esi, distKm);

                trips.addLast(new BikeTrip(nextId++, tot, st, et, ssi, esi, esn, ssn, bikeId, mt));
                count++;
            }
        }
        return count;
    }

    public void saveProcessedCsv(File out) throws IOException {
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(out)))) {
            pw.println("TripID,ToT,StartTime,EndTime,StartStationID,StartStationName,EndStationID,EndStationName,BikeID,MemberType");
            for (SinglyLinkedList.Node<BikeTrip> c = trips.getHead(); c != null; c = c.next) {
                BikeTrip t = c.data;
                pw.println(t.GetTripID() + "," + t.GetTot() + "," + q(t.GetST()) + "," + q(t.GetET()) + ","
                        + q(t.GetSSI()) + "," + q(t.getStartStationName()) + ","
                        + q(t.GetESI()) + "," + q(t.getEndStationName()) + ","
                        + q(t.getBikeID()) + "," + q(t.MT()));
            }
        }
    }

    private Station ensureStation(String id, String name, double lat, double lon) {
        Station s = stations.get(id);
        if (s == null) {
            s = new Station(id, name, lat, lon, 24, 12, 12, 0);
            stations.put(id, s);
        }
        return s;
    }

    public BikeTrip[] getTrips() {
        BikeTrip[] arr = new BikeTrip[trips.size()];
        int i = 0;
        for (SinglyLinkedList.Node<BikeTrip> c = trips.getHead(); c != null; c = c.next) arr[i++] = c.data;
        return arr;
    }

    public Station[] getStations() {
        Object[] vals = stations.values();
        Station[] arr = new Station[vals.length];
        for (int i = 0; i < vals.length; i++) arr[i] = (Station) vals[i];
        return arr;
    }

    public StationGraph getGraph() { return graph; }

    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private int parseTot(String raw, LocalDateTime a, LocalDateTime b) {
        try { return Integer.parseInt(raw); }
        catch (Exception e) { return (int) Math.max(0, Duration.between(a, b).getSeconds()); }
    }

    private LocalDateTime parseDt(String raw) {
        for (DateTimeFormatter f : FMTS) {
            try { return LocalDateTime.parse(raw, f); } catch (Exception ignored) {}
        }
        return null;
    }

    private double parseDbl(String raw, double fb) {
        try { return Double.parseDouble(raw); } catch (Exception e) { return fb; }
    }

    private String q(String s) {
        if (s == null) return "";
        return s.contains(",") ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }

    private String[] splitCsv(String line) {
        String[] parts = new String[16];
        int n = 0;
        StringBuilder sb = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') quoted = !quoted;
            else if (ch == ',' && !quoted) {
                if (n == parts.length) {
                    String[] grown = new String[parts.length * 2];
                    System.arraycopy(parts, 0, grown, 0, parts.length);
                    parts = grown;
                }
                parts[n++] = sb.toString();
                sb.setLength(0);
            } else sb.append(ch);
        }
        parts[n++] = sb.toString();
        String[] out = new String[n];
        System.arraycopy(parts, 0, out, 0, n);
        return out;
    }
}