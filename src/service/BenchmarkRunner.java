package service;

import Model.BikeTrip;
import algo.SearchSortEngine;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Random;

public class BenchmarkRunner {

    public static void run(BikeTrip[] loaded, int[] sizes) {
        System.out.printf("%-10s | %-12s | %-12s | %-10s | %-10s | %-8s%n",
                "Records", "MergeSort", "BubbleSort", "CPU(ms)", "Mem(MB)", "Accuracy");
        System.out.println("-".repeat(74));

        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        boolean cpuOk = mx.isCurrentThreadCpuTimeSupported();
        if (cpuOk && !mx.isThreadCpuTimeEnabled()) mx.setThreadCpuTimeEnabled(true);

        Random rng = new Random(2026);
        for (int n : sizes) {
            BikeTrip[] sample = buildSample(loaded, n, rng);

            Runtime rt = Runtime.getRuntime();
            rt.gc();
            long mem0 = rt.totalMemory() - rt.freeMemory();
            long cpu0 = cpuOk ? mx.getCurrentThreadCpuTime() : 0L;

            BikeTrip[] mCopy = sample.clone();
            long t0 = System.nanoTime();
            SearchSortEngine.mergeSortTrips(mCopy, SearchSortEngine.SortField.TRIP_DURATION);
            double mergeMs = (System.nanoTime() - t0) / 1_000_000.0;

            long cpu1 = cpuOk ? mx.getCurrentThreadCpuTime() : 0L;
            long mem1 = rt.totalMemory() - rt.freeMemory();
            double cpuMs = (cpu1 - cpu0) / 1_000_000.0;
            double memMb = Math.max(0.0, (mem1 - mem0) / (1024.0 * 1024.0));

            boolean sortedOk = isSorted(mCopy);
            int key = mCopy[mCopy.length / 2].GetTot();
            boolean searchOk = SearchSortEngine.binarySearchDuration(mCopy, key) >= 0;

            String bubbleCol;
            if (n <= 25_000) {
                BikeTrip[] bCopy = sample.clone();
                long b0 = System.nanoTime();
                SearchSortEngine.bubbleSortTripsByDuration(bCopy);
                bubbleCol = String.format("%8.2f ms", (System.nanoTime() - b0) / 1_000_000.0);
            } else {
                bubbleCol = "skip O(n^2)";
            }

            System.out.printf("%-10d | %9.2f ms | %-12s | %7.2f ms | %7.2f MB | %-8s%n",
                    n, mergeMs, bubbleCol, cpuMs, memMb, (sortedOk && searchOk) ? "PASS" : "FAIL");
        }
    }

    private static BikeTrip[] buildSample(BikeTrip[] src, int n, Random rng) {
        BikeTrip[] out = new BikeTrip[n];
        for (int i = 0; i < n; i++) {
            if (src != null && src.length > 0) {
                out[i] = src[i % src.length];
            } else {
                int tot = 60 + rng.nextInt(5400);
                out[i] = new BikeTrip(i + 1, tot, "2026-05-01 08:00:00", "2026-05-01 08:15:00",
                        "31200", "31623", "Union Station", "Dupont Circle",
                        "B" + (1000 + (i % 2500)), (i % 2 == 0) ? "member" : "casual");
            }
        }
        return out;
    }

    private static boolean isSorted(BikeTrip[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i].GetTot() < arr[i - 1].GetTot()) return false;
        }
        return true;
    }
}