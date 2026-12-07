package algo;

import Model.BikeTrip;
import Model.Station;
import ds.SinglyLinkedList;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SearchSortEngine {

    public enum SortField {
        TRIP_DURATION,
        TIME_OF_DAY,
        RIDE_FREQUENCY,
        STATION_POPULARITY,
        AVG_TRIP_DISTANCE,
        AVAILABLE_BIKES
    }

    private static final DateTimeFormatter[] DT_FMTS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("M/d/yyyy H:mm"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    };

    public static BikeTrip[] searchByBikeId(BikeTrip[] trips, String bikeId) {
        SinglyLinkedList<BikeTrip> res = new SinglyLinkedList<>();
        for (BikeTrip t : trips) {
            if (t.getBikeID().equalsIgnoreCase(bikeId.trim())) res.addLast(t);
        }
        return toTripArray(res);
    }

    public static BikeTrip[] searchByStationName(BikeTrip[] trips, String name) {
        String q = name.trim().toLowerCase();
        SinglyLinkedList<BikeTrip> res = new SinglyLinkedList<>();
        for (BikeTrip t : trips) {
            if (t.getStartStationName().toLowerCase().contains(q)
                    || t.getEndStationName().toLowerCase().contains(q)) {
                res.addLast(t);
            }
        }
        return toTripArray(res);
    }

    public static BikeTrip[] searchByStationId(BikeTrip[] trips, String stationId) {
        String q = stationId.trim();
        SinglyLinkedList<BikeTrip> res = new SinglyLinkedList<>();
        for (BikeTrip t : trips) {
            if (t.GetSSI().equals(q) || t.GetESI().equals(q)) res.addLast(t);
        }
        return toTripArray(res);
    }

    public static BikeTrip[] searchByDate(BikeTrip[] trips, LocalDate date) {
        SinglyLinkedList<BikeTrip> res = new SinglyLinkedList<>();
        for (BikeTrip t : trips) {
            LocalDateTime dt = parseStart(t.GetST());
            if (dt != null && dt.toLocalDate().equals(date)) res.addLast(t);
        }
        return toTripArray(res);
    }

    public static BikeTrip[] searchByMemberType(BikeTrip[] trips, String memberType) {
        SinglyLinkedList<BikeTrip> res = new SinglyLinkedList<>();
        for (BikeTrip t : trips) {
            if (t.MT().equalsIgnoreCase(memberType.trim())) res.addLast(t);
        }
        return toTripArray(res);
    }

    public static int binarySearchDuration(BikeTrip[] sortedTrips, int targetTot) {
        int lo = 0, hi = sortedTrips.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            int v = sortedTrips[mid].GetTot();
            if (v == targetTot) return mid;
            if (v < targetTot) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    public static void mergeSortTrips(BikeTrip[] arr, SortField field) {
        if (arr == null || arr.length < 2) return;
        mergeTripsRec(arr, new BikeTrip[arr.length], 0, arr.length - 1, field);
    }

    private static void mergeTripsRec(BikeTrip[] arr, BikeTrip[] aux, int l, int r, SortField field) {
        if (l >= r) return;
        int m = l + (r - l) / 2;
        mergeTripsRec(arr, aux, l, m, field);
        mergeTripsRec(arr, aux, m + 1, r, field);
        System.arraycopy(arr, l, aux, l, r - l + 1);
        int i = l, j = m + 1, k = l;
        while (i <= m && j <= r) {
            if (compareTrip(aux[i], aux[j], field) <= 0) arr[k++] = aux[i++];
            else arr[k++] = aux[j++];
        }
        while (i <= m) arr[k++] = aux[i++];
        while (j <= r) arr[k++] = aux[j++];
    }

    private static int compareTrip(BikeTrip a, BikeTrip b, SortField field) {
        if (field == SortField.TIME_OF_DAY) {
            LocalDateTime da = parseStart(a.GetST());
            LocalDateTime db = parseStart(b.GetST());
            int sa = da != null ? da.toLocalTime().toSecondOfDay() : 0;
            int sb = db != null ? db.toLocalTime().toSecondOfDay() : 0;
            return Integer.compare(sa, sb);
        }
        return Integer.compare(a.GetTot(), b.GetTot());
    }

    public static void bubbleSortTripsByDuration(BikeTrip[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (arr[j].GetTot() > arr[j + 1].GetTot()) {
                    BikeTrip tmp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
    }

    public static void mergeSortStationsDesc(Station[] arr, SortField field) {
        if (arr == null || arr.length < 2) return;
        mergeStationsRec(arr, new Station[arr.length], 0, arr.length - 1, field);
    }

    private static void mergeStationsRec(Station[] arr, Station[] aux, int l, int r, SortField field) {
        if (l >= r) return;
        int m = l + (r - l) / 2;
        mergeStationsRec(arr, aux, l, m, field);
        mergeStationsRec(arr, aux, m + 1, r, field);
        System.arraycopy(arr, l, aux, l, r - l + 1);
        int i = l, j = m + 1, k = l;
        while (i <= m && j <= r) {
            if (compareStationDesc(aux[i], aux[j], field) <= 0) arr[k++] = aux[i++];
            else arr[k++] = aux[j++];
        }
        while (i <= m) arr[k++] = aux[i++];
        while (j <= r) arr[k++] = aux[j++];
    }

    private static int compareStationDesc(Station a, Station b, SortField field) {
        return switch (field) {
            case AVG_TRIP_DISTANCE -> Double.compare(b.getAvgDistanceKm(), a.getAvgDistanceKm());
            case AVAILABLE_BIKES -> Integer.compare(b.GetAvaliableBikes(), a.GetAvaliableBikes());
            default -> Integer.compare(b.totalTrips(), a.totalTrips());
        };
    }

    public static LocalDateTime parseStart(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        for (DateTimeFormatter f : DT_FMTS) {
            try { return LocalDateTime.parse(s, f); } catch (Exception ignored) {}
        }
        return null;
    }

    private static BikeTrip[] toTripArray(SinglyLinkedList<BikeTrip> list) {
        BikeTrip[] out = new BikeTrip[list.size()];
        int i = 0;
        for (SinglyLinkedList.Node<BikeTrip> c = list.getHead(); c != null; c = c.next) out[i++] = c.data;
        return out;
    }
}