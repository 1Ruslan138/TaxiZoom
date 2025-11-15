package com.example.taxizoom;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class YandexRouteResponse {
    @SerializedName("options")
    private List<TaxiOption> options;

    public List<TaxiOption> getOptions() {
        return options;
    }

    public static class TaxiOption {
        @SerializedName("class_name")
        private String className;

        @SerializedName("price")
        private PriceInfo price;

        @SerializedName("waiting_time")
        private double waitingTime;

        public String getClassName() {
            return className;
        }

        public PriceInfo getPrice() {
            return price;
        }

        public double getWaitingTime() {
            return waitingTime;
        }
    }

    public static class PriceInfo {
        @SerializedName("price")
        private double price;

        @SerializedName("price_text")
        private String priceText;

        public double getPrice() {
            return price;
        }

        public String getPriceText() {
            return priceText;
        }
    }
}