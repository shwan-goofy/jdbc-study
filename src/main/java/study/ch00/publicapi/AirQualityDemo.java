package study.ch00.publicapi;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

import study.ch00.publicapi.SeoulAirQualityClient.Reading;

public final class AirQualityDemo {
    private AirQualityDemo() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        var readings = new SeoulAirQualityClient().getAirQuality(5);
        var highest = highestFineDust(readings);
        System.out.printf("조회한 %d곳 중 초미세먼지 최고: %s %d µg/m³%n",
                readings.size(), highest.district(), highest.fineDust());
    }

    static Reading highestFineDust(List<Reading> readings) {
        return readings.stream().max(Comparator.comparingInt(Reading::fineDust)).orElseThrow();
    }
}
