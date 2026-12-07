package algo;

import Model.BikeTrip;
import Model.Station;
import ds.CustomHashTable;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.Month;

public class AnalyticsEngine {

    public static class MemberSummary {
        public final String memberType;
        public long trips;
        public long totalSeconds;
        public MemberSummary(String memberType) { this.memberType = memberType; }
        public void add(int sec) { trips++; totalSeconds += sec; }
    }

    public static class Report {
        public final int[] hourly = new int[24];
        public final int[] monthly = new int[12];
        public final int[] seasonal = new int[4]; // Win, Spr, Sum, Fall
        public final int[] durationBuckets = new int[6]; // <5m, 5-15m, 15-30m, 30-45m, 45-60m, 60m+
        public long weekdayTrips;
        public long weekendTrips;
        public final CustomHashTable<String, MemberSummary> members = new CustomHashTable<>(16);
    }

    public static Report generate(BikeTrip[] trips) {
        Report r = new Report();
        for (BikeTrip t : trips) {
            LocalDateTime dt = SearchSortEngine.parseStart(t.GetST());
            if (dt != null) {
                r.hourly[dt.getHour()]++;
                Month m = dt.getMonth();
                r.monthly[m.getValue() - 1]++;
                r.seasonal[seasonIdx(m)]++;
                DayOfWeek dow = dt.getDayOfWeek();
                if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) r.weekendTrips++;
                else r.weekdayTrips++;
            }

            int sec = t.GetTot();
            int b = sec < 300 ? 0 : sec < 900 ? 1 : sec < 1800 ? 2 : sec < 2700 ? 3 : sec < 3600 ? 4 : 5;
            r.durationBuckets[b]++;

            String mt = (t.MT() == null || t.MT().isBlank()) ? "unknown" : t.MT().trim();
            MemberSummary ms = r.members.get(mt);
            if (ms == null) { ms = new MemberSummary(mt); r.members.put(mt, ms); }
            ms.add(sec);
        }
        return r;
    }

    private static int seasonIdx(Month m) {
        return switch (m) {
            case DECEMBER, JANUARY, FEBRUARY -> 0;
            case MARCH, APRIL, MAY -> 1;
            case JUNE, JULY, AUGUST -> 2;
            case SEPTEMBER, OCTOBER, NOVEMBER -> 3;
        };
    }

    public static Station[] topBusiest(Station[] stations, int limit) {
        Station[] copy = stations.clone();
        SearchSortEngine.mergeSortStationsDesc(copy, SearchSortEngine.SortField.STATION_POPULARITY);
        int n = Math.min(limit, copy.length);
        Station[] out = new Station[n];
        System.arraycopy(copy, 0, out, 0, n);
        return out;
    }

    public static Station[] leastUtilized(Station[] stations, int limit) {
        Station[] copy = stations.clone();
        SearchSortEngine.mergeSortStationsDesc(copy, SearchSortEngine.SortField.STATION_POPULARITY);
        int n = Math.min(limit, copy.length);
        Station[] out = new Station[n];
        for (int i = 0; i < n; i++) out[i] = copy[copy.length - 1 - i];
        return out;
    }

    public static String barChart(String title, String[] labels, int[] values, int width) {
        StringBuilder sb = new StringBuilder("--- ").append(title).append(" ---\n");
        int max = 1;
        for (int v : values) if (v > max) max = v;
        for (int i = 0; i < labels.length; i++) {
            int len = (int) Math.round(((double) values[i] / max) * width);
            sb.append(String.format("%-10s | %7d | %s%n", labels[i], values[i], "#".repeat(Math.max(0, len))));
        }
        return sb.toString();
    }
}