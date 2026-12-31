package study.ch00.publicapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "SEOUL_API_LIVE", matches = "1")
class SeoulAirQualityLiveTest {
    private final SeoulAirQualityClient client = new SeoulAirQualityClient();

    @Test
    void returnsFiveRowsForThePublishedSample() throws IOException, InterruptedException {
        // given
        int endIndex = 5;
        // when
        var readings = client.getAirQuality(endIndex);
        // then
        assertEquals(5, readings.size());
    }

    @Test
    void returnsThreeRowsWhenTheEndIndexChanges() throws IOException, InterruptedException {
        // given
        int endIndex = 3;
        // when
        var readings = client.getAirQuality(endIndex);
        // then
        assertEquals(3, readings.size());
    }

    @Test
    void returnsAnXmlErrorWhenTheSampleRangeIsExceeded() {
        // given
        int endIndex = 6;
        // when
        var error = assertThrows(IOException.class, () -> client.getAirQuality(endIndex));
        // then
        assertTrue(error.getMessage().contains("HTTP 200, Content-Type=application/xml"));
        assertTrue(error.getMessage().contains("ERROR-335"));
    }
}
