import Model.BikeTrip;
import Model.Station;
import algo.AnalyticsEngine;
import algo.GraphEngine;
import algo.SearchSortEngine;
import algo.TreeEngine;
import cli.HeadlessCli;
import ds.SinglyLinkedList;
import ds.StationBST;
import ds.StationMaxHeap;
import service.BenchmarkRunner;
import service.DatasetManager;

import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println(" Capital Bikeshare Algorithmic Analysis System");
        System.out.println("====================================================");

        //   java Main --demo            -> runs a built-in demo of all structures & algorithms
        //   java Main --benchmark       -> runs scalability benchmarks immediately
        //   java Main trips1.csv ...    -> imports CSV file(s) and opens interactive CLI
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runBuiltInDemo();
            return;
        }

        if (args.length > 0 && "--benchmark".equalsIgnoreCase(args[0])) {
            BenchmarkRunner.run(new BikeTrip[0], new int[]{1_000, 10_000, 50_000, 250_000});
            return;
        }

        // Default: pass any CSV paths to HeadlessCli and start the interactive menu
        HeadlessCli.main(args);
    }

    /**
     * Self-contained demonstration verifying all required data structures, algorithms,
     * and the redistribution priority queue using the prompt's station example.
     */
    private static void runBuiltInDemo() {
        DatasetManager dm = new DatasetManager();

        Station union = new Station("31623", "Union Station", 38.8972, -77.0063, 35, 35, 0, 9800);
        Station dupont = new Station("31201", "Dupont Circle", 38.9096, -77.0434, 32, 30, 2, 7600);
        Station smithsonian = new Station("31249", "Smithsonian", 38.8880, -77.0260, 27, 22, 5, 5100);
        Station georgetown = new Station("31236", "Georgetown", 38.9050, -77.0620, 20, 8, 12, 2900);

        Station[] stations = {union, dupont, smithsonian, georgetown};

        StationBST bst = new StationBST();
        for (Station s : stations) bst.insert(s);

        System.out.println("\n[1] BST In-Order Traversal (Sorted by Total Trips):");
        SinglyLinkedList<Station> ordered = new SinglyLinkedList<>();
        TreeEngine.inOrder(bst.getRoot(), ordered);
        for (SinglyLinkedList.Node<Station> c = ordered.getHead(); c != null; c = c.next) {
            System.out.printf("  %s (%s) -> %,d trips%n",
                    c.data.GetStationName(), c.data.getSI(), c.data.totalTrips());
        }

        double vehicleLat = 38.8983, vehicleLon = -77.0280;
        int hourOfDay = 8; // Morning rush hour
        StationMaxHeap pq = new StationMaxHeap(stations.length);

        for (Station s : stations) {
            double score = computeRedistributionPriority(s, 9800, hourOfDay, vehicleLat, vehicleLon);
            s.setPriorityScore(score);
            pq.insert(s);
        }

        System.out.println("\n[2] Redistribution Priority Queue Dispatch Order:");
        int rank = 1;
        while (!pq.isEmpty()) {
            Station s = pq.extractMax();
            System.out.printf("  #%d: %-15s | Bikes: %2d | Empty Docks: %2d | Priority: %.4f%n",
                    rank++, s.GetStationName(), s.GetAvaliableBikes(),
                    s.GetAvaliableDocks(), s.getPriorityScore());
        }

        for (Station s : stations) dm.getGraph().getOrAddStation(s);
        dm.getGraph().recordRoute("31623", "31249", DatasetManager.haversineKm(38.8972, -77.0063, 38.8880, -77.0260));
        dm.getGraph().recordRoute("31249", "31201", DatasetManager.haversineKm(38.8880, -77.0260, 38.9096, -77.0434));
        dm.getGraph().recordRoute("31201", "31236", DatasetManager.haversineKm(38.9096, -77.0434, 38.9050, -77.0620));

        Integer src = dm.getGraph().getIndex("31623");
        Integer dst = dm.getGraph().getIndex("31236");
        GraphEngine.PathResult path = GraphEngine.shortestPath(dm.getGraph(), src, dst);

        System.out.printf("%n[3] Dijkstra Shortest Path (Union Station -> Georgetown): %.2f km%n", path.totalKm);
        for (Station s : path.stations) {
            System.out.println("  -> " + s.GetStationName() + " [" + s.getSI() + "]");
        }

        BikeTrip[] trips = {
                new BikeTrip(1, 720, "2026-05-01 08:10:00", "2026-05-01 08:22:00", "31623", "31249", "Smithsonian", "Union Station", "W101", "member"),
                new BikeTrip(2, 310, "2026-05-01 08:15:00", "2026-05-01 08:20:10", "31201", "31236", "Georgetown", "Dupont Circle", "W102", "casual"),
                new BikeTrip(3, 1450, "2026-05-01 17:30:00", "2026-05-01 17:54:10", "31236", "31623", "Union Station", "Georgetown", "W103", "member")
        };

        SearchSortEngine.mergeSortTrips(trips, SearchSortEngine.SortField.TRIP_DURATION);
        int foundIdx = SearchSortEngine.binarySearchDuration(trips, 720);
        System.out.printf("%n[4] Merge Sort + Binary Search (target=720s): found at index %d (TripID=%d)%n",
                foundIdx, trips[foundIdx].GetTripID());

        System.out.println("\n[5] Quick Scalability Benchmark:");
        BenchmarkRunner.run(trips, new int[]{1_000, 10_000, 50_000});
    }

    private static double computeRedistributionPriority(Station s, int maxTrips, int hour,
                                                        double vLat, double vLon) {
        int cap = Math.max(1, s.GetTotalDocks());
        double scarcity = 1.0 - ((double) s.GetAvaliableBikes() / cap);
        double emptyDockRatio = (double) s.GetAvaliableDocks() / cap;
        double demand = (double) s.totalTrips() / Math.max(1, maxTrips);
        double peakMultiplier = ((hour >= 7 && hour <= 9) || (hour >= 16 && hour <= 19)) ? 1.25 : 1.0;
        double distKm = DatasetManager.haversineKm(vLat, vLon, s.GetLatitude(), s.GetLongitute());

        double raw = (0.45 * scarcity + 0.35 * demand + 0.20 * emptyDockRatio) * peakMultiplier;
        return raw / (1.0 + 0.15 * distKm);
    }
}