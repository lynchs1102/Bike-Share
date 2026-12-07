package cli;

import Model.BikeTrip;
import Model.Station;
import algo.*;
import service.BenchmarkRunner;
import service.DatasetManager;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Scanner;

public class HeadlessCli {
    private static final DatasetManager dm = new DatasetManager();

    public static void main(String[] args) {
        for (String path : args) {
            try {
                int added = dm.importCsv(new File(path));
                System.out.printf("Loaded %,d trips from %s%n", added, path);
            } catch (IOException e) {
                System.out.println("Error loading " + path + ": " + e.getMessage());
            }
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.printf("%n=== Bikeshare Headless CLI (Trips: %,d | Stations: %d) ===%n",
                    dm.getTrips().length, dm.getStations().length);
            System.out.println("1. Import CSV file(s)");
            System.out.println("2. Save processed CSV");
            System.out.println("3. Search trips");
            System.out.println("4. Sort trips/stations");
            System.out.println("5. Graph & routes");
            System.out.println("6. Ridership & station report + charts");
            System.out.println("7. Run performance benchmarks");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            switch (sc.nextLine().trim()) {
                case "1" -> importFiles(sc);
                case "2" -> saveFile(sc);
                case "3" -> search(sc);
                case "4" -> sort(sc);
                case "5" -> graphMenu(sc);
                case "6" -> reportMenu();
                case "7" -> BenchmarkRunner.run(dm.getTrips(), new int[]{1_000, 10_000, 50_000, 250_000});
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void importFiles(Scanner sc) {
        System.out.print("CSV path(s) separated by commas: ");
        for (String p : sc.nextLine().split(",")) {
            try {
                File f = new File(p.trim());
                System.out.printf("Imported %,d trips from %s%n", dm.importCsv(f), f.getPath());
            } catch (IOException e) {
                System.out.println("Failed: " + e.getMessage());
            }
        }
    }

    private static void saveFile(Scanner sc) {
        System.out.print("Output path: ");
        try {
            dm.saveProcessedCsv(new File(sc.nextLine().trim()));
            System.out.println("Saved.");
        } catch (IOException e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    private static void search(Scanner sc) {
        BikeTrip[] trips = dm.getTrips();
        if (trips.length == 0) { System.out.println("No trips loaded."); return; }
        System.out.println("a) BikeID  b) StationName  c) Date(YYYY-MM-DD)  d) MemberType  e) Duration(sec)  f) StationID");
        System.out.print("Field: ");
        String f = sc.nextLine().trim().toLowerCase();
        System.out.print("Query: ");
        String q = sc.nextLine().trim();

        BikeTrip[] res = switch (f) {
            case "a" -> SearchSortEngine.searchByBikeId(trips, q);
            case "b" -> SearchSortEngine.searchByStationName(trips, q);
            case "c" -> SearchSortEngine.searchByDate(trips, LocalDate.parse(q));
            case "d" -> SearchSortEngine.searchByMemberType(trips, q);
            case "e" -> {
                BikeTrip[] sorted = trips.clone();
                SearchSortEngine.mergeSortTrips(sorted, SearchSortEngine.SortField.TRIP_DURATION);
                int idx = SearchSortEngine.binarySearchDuration(sorted, Integer.parseInt(q));
                System.out.println(idx >= 0
                        ? "Found at index " + idx + ": TripID=" + sorted[idx].GetTripID() + " ToT=" + sorted[idx].GetTot()
                        : "Not found.");
                yield new BikeTrip[0];
            }
            case "f" -> SearchSortEngine.searchByStationId(trips, q);
            default -> new BikeTrip[0];
        };
        for (int i = 0; i < Math.min(15, res.length); i++) {
            System.out.printf("  TripID=%d | ToT=%ds | %s -> %s | Bike=%s | %s%n",
                    res[i].GetTripID(), res[i].GetTot(), res[i].getStartStationName(),
                    res[i].getEndStationName(), res[i].getBikeID(), res[i].MT());
        }
    }

    private static void sort(Scanner sc) {
        System.out.println("1) TripDuration  2) TimeOfDay  3) RideFrequency  4) StationPopularity  5) AvgTripDist  6) AvailableBikes");
        System.out.print("Sort: ");
        String opt = sc.nextLine().trim();
        if (opt.equals("1") || opt.equals("2")) {
            BikeTrip[] arr = dm.getTrips();
            SearchSortEngine.mergeSortTrips(arr, opt.equals("1")
                    ? SearchSortEngine.SortField.TRIP_DURATION
                    : SearchSortEngine.SortField.TIME_OF_DAY);
            for (int i = 0; i < Math.min(15, arr.length); i++) {
                System.out.printf("  TripID=%d | ToT=%ds | Start=%s%n", arr[i].GetTripID(), arr[i].GetTot(), arr[i].GetST());
            }
        } else {
            SearchSortEngine.SortField sf = switch (opt) {
                case "3" -> SearchSortEngine.SortField.RIDE_FREQUENCY;
                case "5" -> SearchSortEngine.SortField.AVG_TRIP_DISTANCE;
                case "6" -> SearchSortEngine.SortField.AVAILABLE_BIKES;
                default -> SearchSortEngine.SortField.STATION_POPULARITY;
            };
            Station[] arr = dm.getStations();
            SearchSortEngine.mergeSortStationsDesc(arr, sf);
            for (int i = 0; i < Math.min(15, arr.length); i++) {
                System.out.printf("  %s [%s] | Trips=%d | AvgDist=%.2f km | Bikes=%d%n",
                        arr[i].GetStationName(), arr[i].getSI(), arr[i].totalTrips(),
                        arr[i].getAvgDistanceKm(), arr[i].GetAvaliableBikes());
            }
        }
    }

    private static void graphMenu(Scanner sc) {
        var g = dm.getGraph();
        if (g.getVertexCount() == 0) { System.out.println("Graph empty."); return; }
        for (Station s : GraphEngine.mostConnected(g, 5)) {
            System.out.printf("  Hub: %s [%s] | Links=%d%n", s.GetStationName(), s.getSI(), s.getDegreeConnections());
        }
        for (GraphEngine.RouteInfo r : GraphEngine.topFrequentRoutes(g, 5)) {
            System.out.printf("  Route: %s -> %s | Trips=%d | %.2f km%n",
                    r.from.GetStationName(), r.to.GetStationName(), r.frequency, r.distanceKm);
        }
        System.out.print("Start StationID (Enter to skip Dijkstra): ");
        String a = sc.nextLine().trim();
        if (!a.isEmpty()) {
            System.out.print("End StationID: ");
            String b = sc.nextLine().trim();
            Integer u = g.getIndex(a), v = g.getIndex(b);
            if (u != null && v != null) {
                GraphEngine.PathResult pr = GraphEngine.shortestPath(g, u, v);
                System.out.printf("Shortest distance: %.2f km%n", pr.totalKm);
                for (Station s : pr.stations) System.out.println("  -> " + s.GetStationName() + " (" + s.getSI() + ")");
            }
        }
    }

    private static void reportMenu() {
        BikeTrip[] trips = dm.getTrips();
        Station[] stations = dm.getStations();
        if (trips.length == 0) { System.out.println("No trips loaded."); return; }
        AnalyticsEngine.Report r = AnalyticsEngine.generate(trips);
        System.out.printf("Weekday vs Weekend: %,d / %,d%n", r.weekdayTrips, r.weekendTrips);
        for (Object o : r.members.values()) {
            AnalyticsEngine.MemberSummary ms = (AnalyticsEngine.MemberSummary) o;
            System.out.printf("  %s: %,d trips%n", ms.memberType, ms.trips);
        }
        Station[] top20 = AnalyticsEngine.topBusiest(stations, 20);
        for (int i = 0; i < top20.length; i++) {
            System.out.printf("  Top %2d: %s (%d trips)%n", i + 1, top20[i].GetStationName(), top20[i].totalTrips());
        }
        System.out.println(AnalyticsEngine.barChart("Duration Buckets",
                new String[]{"<5m", "5-15m", "15-30m", "30-45m", "45-60m", "60m+"}, r.durationBuckets, 36));
        System.out.println(AnalyticsEngine.barChart("Seasonal Ridership",
                new String[]{"Winter", "Spring", "Summer", "Fall"}, r.seasonal, 36));
        System.out.println(AnalyticsEngine.barChart("Monthly Ridership",
                new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"},
                r.monthly, 36));
    }
}