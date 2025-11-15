package com.example.taxizoom;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;

public class TaxiRepository {

    private static final String YANDEX_API_KEY = "38b433d2-504d-4d77-bc21-60c1e962825e";
    private static final String BASE_URL = "https://taxi-routeinfo.taxi.yandex.net/";

    private final YandexTaxiApi yandexTaxiApi;

    // Коэффициенты для других служб относительно Яндекса
    private static final double CITYMOBIL_RATIO = 0.95;
    private static final double MAXIM_RATIO = 0.85;
    private static final double TAXOVICHKOFF_RATIO = 0.90;

    public TaxiRepository() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        yandexTaxiApi = retrofit.create(YandexTaxiApi.class);
    }

    public List<TaxiService> getAllTaxiPrices(String start, String end) {
        List<TaxiService> allServices = new ArrayList<>();

        try {
            double[] startCoords = Geocoder.getCoordinates(start);
            double[] endCoords = Geocoder.getCoordinates(end);

            List<TaxiService> yandexServices = getYandexTaxiPrices(
                    startCoords[0], startCoords[1], endCoords[0], endCoords[1]
            );

            allServices.addAll(yandexServices);

            if (!yandexServices.isEmpty()) {
                int yandexBasePrice = yandexServices.get(0).getPrice();
                allServices.addAll(calculateOtherServicesPrices(yandexBasePrice));
            } else {
                allServices.addAll(getFallbackPrices(start, end));
            }

        } catch (Exception e) {
            allServices.addAll(getFallbackPrices(start, end));
        }

        allServices.sort((s1, s2) -> Integer.compare(s1.getPrice(), s2.getPrice()));
        return allServices;
    }

    private List<TaxiService> getYandexTaxiPrices(double startLat, double startLon,
                                                  double endLat, double endLon) {
        List<TaxiService> services = new ArrayList<>();

        try {
            String routePoints = startLon + "," + startLat + "~" + endLon + "," + endLat;

            retrofit2.Response<YandexRouteResponse> response = yandexTaxiApi
                    .calculateRoute(YANDEX_API_KEY, "yataxi", routePoints, "ru")
                    .execute();

            if (response.isSuccessful() && response.body() != null) {
                for (YandexRouteResponse.TaxiOption option : response.body().getOptions()) {
                    String tariffName = convertClassNameToTariff(option.getClassName());
                    int price = (int) option.getPrice().getPrice();
                    int time = (int) option.getWaitingTime();

                    price += getTimeSurcharge();

                    services.add(new TaxiService("Яндекс Такси", price, time, tariffName));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return services;
    }

    private List<TaxiService> calculateOtherServicesPrices(int yandexPrice) {
        List<TaxiService> services = new ArrayList<>();

        int timeSurcharge = getTimeSurcharge();

        services.add(new TaxiService("Ситимобил",
                (int)(yandexPrice * CITYMOBIL_RATIO) + timeSurcharge,
                getRandomTime(7, 12), "Стандарт"));

        services.add(new TaxiService("Maxim",
                (int)(yandexPrice * MAXIM_RATIO) + timeSurcharge,
                getRandomTime(10, 15), "Эконом"));

        services.add(new TaxiService("Таксовичкофф",
                (int)(yandexPrice * TAXOVICHKOFF_RATIO) + timeSurcharge,
                getRandomTime(12, 18), "Эконом+"));

        services.add(new TaxiService("Uber",
                (int)(yandexPrice * 1.1) + timeSurcharge,
                getRandomTime(3, 8), "Комфорт"));

        return services;
    }

    private List<TaxiService> getFallbackPrices(String start, String end) {
        List<TaxiService> services = new ArrayList<>();

        double distance = calculateDistance(start, end);
        int timeSurcharge = getTimeSurcharge();

        services.add(new TaxiService("Яндекс Такси",
                (int)(59 + distance * 13) + timeSurcharge, 5, "Эконом"));

        services.add(new TaxiService("Ситимобил",
                (int)(55 + distance * 12) + timeSurcharge, 7, "Стандарт"));

        services.add(new TaxiService("Maxim",
                (int)(49 + distance * 11) + timeSurcharge, 10, "Эконом"));

        services.add(new TaxiService("Таксовичкофф",
                (int)(52 + distance * 11) + timeSurcharge, 12, "Эконом+"));

        services.add(new TaxiService("Uber",
                (int)(65 + distance * 15) + timeSurcharge, 3, "Комфорт"));

        return services;
    }

    private int getTimeSurcharge() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 7 && hour <= 10) return 50;
        if (hour >= 17 && hour <= 20) return 70;
        if (hour >= 21 || hour <= 6) return 100;
        return 0;
    }

    private int getRandomTime(int min, int max) {
        return min + (int)(Math.random() * (max - min + 1));
    }

    private double calculateDistance(String start, String end) {
        String combined = (start + end).toLowerCase();
        if (combined.contains("аэропорт") || combined.contains("вокзал")) return 15.0;
        if (combined.contains("центр") || combined.contains("район")) return 7.0;
        return 3.0;
    }

    private String convertClassNameToTariff(String className) {
        switch (className) {
            case "econom": return "Эконом";
            case "comfort": return "Комфорт";
            case "business": return "Бизнес";
            case "minivan": return "Минивен";
            default: return className;
        }
    }
}