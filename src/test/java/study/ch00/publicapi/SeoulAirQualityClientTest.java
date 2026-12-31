package study.ch00.publicapi;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeoulAirQualityClientTest {
    @Test
    void readsFineDustStringsAndFindsTheHighestNumber() throws IOException {
        // given: 문자 순서와 숫자 순서가 다른 농도 값
        var body = """
                {"ListAirQualityByDistrictService": {
                  "RESULT": {"CODE": "INFO-000"},
                  "row": [
                    {"MSRSTN_NM": "종로구", "FPM": "9"},
                    {"MSRSTN_NM": "중구", "FPM": "100"}
                  ]
                }}
                """;

        // when
        var readings = SeoulAirQualityClient.decode(200, "application/json;charset=UTF-8", body);
        var highest = AirQualityDemo.highestFineDust(readings);

        // then
        assertEquals(new SeoulAirQualityClient.Reading("중구", 100), highest);
    }

    @Test
    void rejectsAnXmlErrorEvenWithHttp200() {
        // given
        var body = "<RESULT><CODE>ERROR-335</CODE><MESSAGE>샘플 조회 범위 초과</MESSAGE></RESULT>";

        // when
        var error = assertThrows(IOException.class,
                () -> SeoulAirQualityClient.decode(200, "application/xml;charset=UTF-8", body));

        // then
        assertTrue(error.getMessage().contains("ERROR-335"));
        assertTrue(error.getMessage().contains("application/xml"));
    }

    @Test
    void rejectsAJsonResultCodeOtherThanSuccessEvenWithHttp200() {
        // given
        var body = """
                {"ListAirQualityByDistrictService": {"RESULT": {"CODE": "INFO-200"}}}
                """;

        // when
        var error = assertThrows(IOException.class,
                () -> SeoulAirQualityClient.decode(200, "application/json", body));

        // then
        assertTrue(error.getMessage().contains("INFO-200"));
    }
}
