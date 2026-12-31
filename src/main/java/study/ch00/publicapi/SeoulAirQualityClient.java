package study.ch00.publicapi;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

// *Client = 외부 http 호출을 하는 전용 클래스
public final class SeoulAirQualityClient {
    private static final String SERVICE = "ListAirQualityByDistrictService";
    private static final String BASE_URL = "http://openapi.seoul.go.kr:8088/sample/json/" + SERVICE;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();

    public List<Reading> getAirQuality(int endIndex) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create(BASE_URL + "/1/" + endIndex + "/"))
                .timeout(TIMEOUT)
                .GET()
                .build();

        var response = http.send(request, HttpResponse.BodyHandlers.ofString());
        var contentType = response.headers().firstValue("Content-Type").orElse("");
        return decode(response.statusCode(), contentType, response.body());
    }

    static List<Reading> decode(int status, String contentType, String body) throws IOException {
        if (status != 200 || !contentType.split(";", 2)[0].strip().equalsIgnoreCase("application/json")) {
            throw new IOException("HTTP " + status + ", Content-Type=" + contentType + ": " + body);
        }

        var data = JSON.readTree(body).path(SERVICE);
        var result = data.path("RESULT");
        if (!"INFO-000".equals(result.path("CODE").asText())) {
            throw new IOException("서울시 API 오류: " + body);
        }

        var rows = data.path("row");
        var readings = new ArrayList<Reading>(rows.size());
        for (var row : rows) {
            String district = row.path("MSRSTN_NM").asText();
            String fineDust = null;
            try {
                fineDust = row.path("FPM").asText();
            }  catch (Exception e){
                fineDust = row.path("FPM_V2").asText();
            }

            readings.add(new Reading(district, Integer.parseInt(fineDust)));
        }
        return readings;
    }

    public record Reading(String district, int fineDust) {
    }
}
