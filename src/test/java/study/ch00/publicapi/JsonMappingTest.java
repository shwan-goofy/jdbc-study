package study.ch00.publicapi;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonMappingTest {
    private static final ObjectMapper JACKSON = new ObjectMapper();
    private static final Gson GSON = new Gson();
    private static final String ROW = """
            {"MSRSTN_NM":"종로구","FPM":"56"}
            """;

    @Test
    void readsOneRowAsATreeAndAsATypedRecord() throws IOException {
        // given: 서울시 응답의 row 한 건에서 이번 실습에 필요한 필드만 발췌한 형식
        // when
        var tree = JACKSON.readTree(ROW);
        var row = JACKSON.readValue(ROW, JacksonRow.class);

        // then: JSON에서 문자열이라는 사실과 Java에 매핑한 이름·값을 각각 확인
        assertTrue(tree.path("FPM").isTextual());
        assertEquals("56", tree.path("FPM").asText());
        assertEquals(new JacksonRow("종로구", "56"), row);
        assertEquals(56, Integer.parseInt(row.fineDust()));
    }

    @Test
    void jacksonAndGsonCanReadEachOthersJsonWithoutChangingTheApiContract() throws IOException {
        // given
        var jacksonRow = JACKSON.readValue(ROW, JacksonRow.class);
        var gsonRow = GSON.fromJson(ROW, GsonRow.class);

        // when: 객체 → JSON
        var jacksonJson = JACKSON.writeValueAsString(jacksonRow);
        var gsonJson = GSON.toJson(gsonRow);

        // then: 키 순서 대신 필드명·값·타입과 상대 라이브러리가 읽은 객체를 비교
        var expected = JACKSON.readTree(ROW);
        assertEquals(expected, JACKSON.readTree(jacksonJson));
        assertEquals(expected, JACKSON.readTree(gsonJson));
        assertEquals(new GsonRow("종로구", "56"), GSON.fromJson(jacksonJson, GsonRow.class));
        assertEquals(new JacksonRow("종로구", "56"), JACKSON.readValue(gsonJson, JacksonRow.class));
    }

    @Test
    void addingAnApiFieldCanBreakTypedJacksonUnlessTheReaderIgnoresIt() throws IOException {
        // given: API가 새 필드를 추가했지만 실습용 record에는 없는 경우
        var expandedRow = """
                {"MSRSTN_NM":"종로구","FPM":"56","CAI_GRD":"나쁨"}
                """;

        // when / then: 기본 Jackson 매퍼는 실패하고, Gson과 이 타입의 관대한 Jackson Reader는 읽음
        var error = assertThrows(UnrecognizedPropertyException.class,
                () -> JACKSON.readValue(expandedRow, JacksonRow.class));
        assertEquals("CAI_GRD", error.getPropertyName());
        assertEquals(new GsonRow("종로구", "56"), GSON.fromJson(expandedRow, GsonRow.class));

        JacksonRow decoded = JACKSON.readerFor(JacksonRow.class)
                .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .readValue(expandedRow);
        assertEquals(new JacksonRow("종로구", "56"), decoded);
    }

    private record JacksonRow(
            @JsonProperty("MSRSTN_NM") String station,
            @JsonProperty("FPM") String fineDust) {
    }

    private record GsonRow(
            @SerializedName("MSRSTN_NM") String station,
            @SerializedName("FPM") String fineDust) {
    }
}
