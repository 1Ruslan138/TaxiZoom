package com.example.taxizoom;

import java.util.HashMap;
import java.util.Map;

public class Geocoder {

    private static final Map<String, double[]> IRKUTSK_COORDINATES = new HashMap<String, double[]>() {{
        put("ленина", new double[]{52.2860, 104.2806});
        put("карла маркса", new double[]{52.2833, 104.2815});
        put("декабрьских событий", new double[]{52.2895, 104.2789});
        put("байкальская", new double[]{52.2917, 104.3022});
        put("гоголя", new double[]{52.2876, 104.2887});
        put("дзержинского", new double[]{52.2756, 104.2764});
        put("сухэ-батора", new double[]{52.2865, 104.2847});
        put("аэропорт", new double[]{52.2683, 104.3889});
        put("вокзал", new double[]{52.2794, 104.3453});
        put("автовокзал", new double[]{52.2728, 104.3322});
        put("центр", new double[]{52.2860, 104.2806});
        put("свердловский", new double[]{52.2750, 104.2900});
        put("октябрьский", new double[]{52.2950, 104.2700});
    }};

    public static double[] getCoordinates(String address) {
        String lowerAddress = address.toLowerCase();

        for (Map.Entry<String, double[]> entry : IRKUTSK_COORDINATES.entrySet()) {
            if (lowerAddress.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return new double[]{52.2860, 104.2806};
    }

    public static boolean isIrkutskAddress(String address) {
        String lowerAddress = address.toLowerCase();
        return lowerAddress.contains("иркутск") ||
                lowerAddress.contains("ирк") ||
                checkIrkutskKeywords(lowerAddress);
    }

    private static boolean checkIrkutskKeywords(String address) {
        String[] keywords = {
                "ленина", "маркса", "декабрьских", "байкальская", "гоголя",
                "дзержинского", "сухэ-батора", "аэропорт", "вокзал", "автовокзал",
                "свердловский", "октябрьский", "центр"
        };

        for (String keyword : keywords) {
            if (address.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}