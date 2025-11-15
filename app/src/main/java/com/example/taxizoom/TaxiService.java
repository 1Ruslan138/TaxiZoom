package com.example.taxizoom;

public class TaxiService {
    private String name;
    private int price;
    private int time;
    private String tariff;

    public TaxiService(String name, int price, int time, String tariff) {
        this.name = name;
        this.price = price;
        this.time = time;
        this.tariff = tariff;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getTime() {
        return time;
    }

    public String getTariff() {
        return tariff;
    }
}