package org.example.jwtauth.weather.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.jwtauth.weather.dto.WeatherResponse;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


/**
 * 날씨 API Service
 *
 * React
 *   ↓
 * WeatherController
 *   ↓
 * WeatherService
 *   ↓
 * 기상청 API
 */
@Service
public class WeatherService {

    /**
     * 기상청 API 인증키
     *
     * application.yml
     *
     * weather:
     *   api:
     *     key: 발급받은_서비스키
     */
    @Value("${weather.api.key}")
    private String apiKey;


    /**
     * 외부 REST API 호출 객체
     */
    private final RestTemplate restTemplate;


    /**
     * JSON 파싱 객체
     */
    private final ObjectMapper objectMapper;

    /**
     * 마지막으로 받아온 17개 지역 날씨 데이터
     */
    private List<WeatherResponse> weatherCache;

    /**
     * 캐시가 어떤 기상청 발표시간 데이터인지 저장
     *
     * 예:
     * 20260814_0030
     */
    private String cachedBaseDateTime;

    /**
     * 생성자
     */
    public WeatherService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }


    /**
     * 특정 지역 날씨 조회
     *
     * @param baseDate 발표 날짜
     * @param baseTime 발표 시간
     * @param nx 격자 X 좌표
     * @param ny 격자 Y 좌표
     *
     * @return 기상청 API JSON 응답
     */
    public String getWeather(
            String baseDate,
            String baseTime,
            int nx,
            int ny
    ) {

        /**
         * 기상청 초단기예보 API 주소
         */
        String url =
                "https://apis.data.go.kr/1360000/"
                        + "VilageFcstInfoService_2.0/getUltraSrtFcst";


        /**
         * Service에 실제로 들어온 API KEY 확인
         *
         * 테스트가 끝나면 삭제해도 된다.
         */
        System.out.println("======================================");

        System.out.println(
                "apiKey length = "
                        + (apiKey == null
                        ? "null"
                        : apiKey.length())
        );

        System.out.println("======================================");


        /**
         * 기상청 API 요청 URL
         *
         * 현재 정상 작동하는 방식 그대로 사용한다.
         */
        String requestUrl =
                url
                        + "?serviceKey=" + apiKey
                        + "&pageNo=1"
                        + "&numOfRows=1000"
                        + "&dataType=JSON"
                        + "&base_date=" + baseDate
                        + "&base_time=" + baseTime
                        + "&nx=" + nx
                        + "&ny=" + ny;


        System.out.println(
                "요청 URL = " + requestUrl
        );


        try {

            /**
             * 완성된 URL을 URI로 변환
             */
            URI requestUri =
                    URI.create(requestUrl);


            /**
             * 기상청 API 호출
             */
            ResponseEntity<String> response =
                    restTemplate.getForEntity(
                            requestUri,
                            String.class
                    );


            /**
             * 실제 HTTP 상태
             */
            System.out.println(
                    "실제 HTTP 상태 = "
                            + response.getStatusCode()
            );


            /**
             * 실제 응답
             */
            System.out.println(
                    "실제 응답 = "
                            + response.getBody()
            );


            return response.getBody();

        } catch (Exception e) {

            System.out.println(
                    "기상청 API 호출 실패"
            );

            System.out.println(
                    "에러 메시지 = "
                            + e.getMessage()
            );


            if (e instanceof org.springframework.web.client.HttpStatusCodeException httpException) {

                System.out.println(
                        "기상청 실제 응답 = "
                                + httpException.getResponseBodyAsString()
                );
            }


            throw e;
        }
    }


    /**
     * 여러 지역의 현재 날씨 조회
     *
     * 현재는 테스트를 위해
     * 서울 / 강남구 / 인천
     * 3개 지역만 호출한다.
     *
     * 정상 작동을 확인한 후
     * 전국 지역으로 확대한다.
     */
    /**
     * 여러 지역의 현재 날씨 조회
     *
     * 서울 / 강남구 / 인천을 조회한다.
     */
    public List<WeatherResponse> getAllWeather() {

        /**
         * React로 전달할 최종 결과
         */
        List<WeatherResponse> result =
                new ArrayList<>();


        /**
         * 현재 날짜 / 시간
         */
        LocalDateTime now =
                LocalDateTime.now();


/**
 * 초단기예보는 매시간 30분에 발표된다.
 *
 * API 서버에 데이터가 등록되는 시간을 고려해서
 * 현재 시각보다 여유 있게 이전 발표시간을 사용한다.
 */
        LocalDateTime baseDateTime =
                now.minusMinutes(45);


/**
 * 기상청 요청 날짜
 *
 * 예:
 * 20260814
 */
        String baseDate =
                baseDateTime.format(
                        DateTimeFormatter.ofPattern("yyyyMMdd")
                );


/**
 * 기상청 요청 발표시간
 *
 * 초단기예보 발표시간은 HH30 형태
 *
 * 예:
 * 22시 → 2230
 */
        String baseTime =
                String.format(
                        "%02d30",
                        baseDateTime.getHour()
                );

/**
 * 캐시 비교용 값
 *
 * 예:
 * 20260814_0030
 */
        String currentBaseDateTime =
                baseDate + "_" + baseTime;


/**
 * ==========================================
 * 캐시 확인
 * ==========================================
 *
 * 이미 같은 발표시간의 날씨 데이터가 있으면
 * 기상청 API를 다시 호출하지 않고
 * 저장되어 있는 데이터를 바로 반환한다.
 */
        if (
                weatherCache != null
                        && cachedBaseDateTime != null
                        && cachedBaseDateTime.equals(currentBaseDateTime)
        ) {

            System.out.println(
                    "날씨 캐시 사용 = "
                            + cachedBaseDateTime
            );

            return weatherCache;
        }


        System.out.println(
                "현재 시간 = " + now
        );

        System.out.println(
                "기상청 baseDate = " + baseDate
        );

        System.out.println(
                "기상청 baseTime = " + baseTime
        );



/**
 * 조회할 17개 시·도 목록
 *
 * name = React와 SVG 매칭에 사용할 이름
 * nx   = 기상청 격자 X
 * ny   = 기상청 격자 Y
 */
        List<Map<String, Object>> locations =
                new ArrayList<>();


/**
 * 서울특별시
 */
        locations.add(
                Map.of(
                        "name", "서울",
                        "nx", 60,
                        "ny", 127
                )
        );


/**
 * 부산광역시
 */
        locations.add(
                Map.of(
                        "name", "부산",
                        "nx", 98,
                        "ny", 76
                )
        );


/**
 * 대구광역시
 */
        locations.add(
                Map.of(
                        "name", "대구",
                        "nx", 89,
                        "ny", 90
                )
        );


/**
 * 인천광역시
 */
        locations.add(
                Map.of(
                        "name", "인천",
                        "nx", 55,
                        "ny", 124
                )
        );


/**
 * 광주광역시
 */
        locations.add(
                Map.of(
                        "name", "광주",
                        "nx", 58,
                        "ny", 74
                )
        );


/**
 * 대전광역시
 */
        locations.add(
                Map.of(
                        "name", "대전",
                        "nx", 67,
                        "ny", 100
                )
        );


/**
 * 울산광역시
 */
        locations.add(
                Map.of(
                        "name", "울산",
                        "nx", 102,
                        "ny", 84
                )
        );


/**
 * 세종특별자치시
 */
        locations.add(
                Map.of(
                        "name", "세종",
                        "nx", 66,
                        "ny", 103
                )
        );


/**
 * 경기도
 */
        locations.add(
                Map.of(
                        "name", "경기",
                        "nx", 60,
                        "ny", 120
                )
        );


/**
 * 강원도
 */
        locations.add(
                Map.of(
                        "name", "강원",
                        "nx", 73,
                        "ny", 134
                )
        );


/**
 * 충청북도
 */
        locations.add(
                Map.of(
                        "name", "충북",
                        "nx", 69,
                        "ny", 107
                )
        );


/**
 * 충청남도
 */
        locations.add(
                Map.of(
                        "name", "충남",
                        "nx", 68,
                        "ny", 100
                )
        );


/**
 * 전라북도
 */
        locations.add(
                Map.of(
                        "name", "전북",
                        "nx", 63,
                        "ny", 89
                )
        );


/**
 * 전라남도
 */
        locations.add(
                Map.of(
                        "name", "전남",
                        "nx", 51,
                        "ny", 67
                )
        );


/**
 * 경상북도
 */
        locations.add(
                Map.of(
                        "name", "경북",
                        "nx", 89,
                        "ny", 91
                )
        );


/**
 * 경상남도
 */
        locations.add(
                Map.of(
                        "name", "경남",
                        "nx", 91,
                        "ny", 77
                )
        );


/**
 * 제주특별자치도
 */
        locations.add(
                Map.of(
                        "name", "제주",
                        "nx", 52,
                        "ny", 38
                )
        );

        /**
         * 지역별 날씨 조회
         */
        for (Map<String, Object> location : locations) {

            String name =
                    (String) location.get("name");

            int nx =
                    (int) location.get("nx");

            int ny =
                    (int) location.get("ny");


            try {

                System.out.println(
                        "======================================"
                );

                System.out.println(
                        name + " 날씨 조회 시작"
                );


                /**
                 * 기상청 API 호출
                 */
                String weatherJson =
                        getWeather(
                                baseDate,
                                baseTime,
                                nx,
                                ny
                        );


                /**
                 * 기상청 JSON에서
                 * 필요한 날씨 정보만 추출
                 */
                WeatherResponse weather =
                        parseWeather(
                                name,
                                nx,
                                ny,
                                weatherJson
                        );


                /**
                 * 최종 결과에 추가
                 */
                result.add(weather);


                System.out.println(
                        name + " 날씨 조회 성공"
                );

            } catch (Exception e) {

                System.out.println(
                        name + " 날씨 조회 실패"
                );

                e.printStackTrace();
            }
        }


        /**
         * ==========================================
         * 조회한 날씨 데이터를 캐시에 저장
         * ==========================================
         *
         * 17개 지역 조회가 모두 끝난 후
         * 결과를 서버 메모리에 저장한다.
         */
        weatherCache =
                new ArrayList<>(result);


/**
 * 현재 기상청 발표시간도 같이 저장한다.
 *
 * 다음 요청에서 같은 발표시간인지
 * 비교하기 위해 사용한다.
 */
        cachedBaseDateTime =
                currentBaseDateTime;


        System.out.println(
                "새 날씨 캐시 저장 = "
                        + cachedBaseDateTime
        );


/**
 * React로 날씨 데이터 반환
 * 모든 지역의 날씨 반환
 */

        return result;
    }



    /**
     * 기상청 API에서 받은 JSON을 분석한다.
     *
     * 기상청 응답에는 여러 시간대의
     * 여러 날씨 데이터가 들어있다.
     *
     * 그중 가장 가까운 시간의
     * 현재 날씨 데이터를 찾아서 반환한다.
     */
    private WeatherResponse parseWeather(
            String name,
            int nx,
            int ny,
            String weatherJson
    ) {

        try {

            /**
             * JSON 문자열 → JsonNode
             */
            JsonNode root =
                    objectMapper.readTree(weatherJson);


            /**
             * response
             */
            JsonNode response =
                    root.path("response");


            /**
             * body
             */
            JsonNode body =
                    response.path("body");


            /**
             * items
             */
            JsonNode items =
                    body.path("items");


            /**
             * item 배열
             */
            JsonNode itemList =
                    items.path("item");


            /**
             * 현재 날씨 값
             */
            String temperature = null;
            String humidity = null;
            String sky = null;
            String precipitationProbability = null;
            String windSpeed = null;


            /**
             * 가장 가까운 시간의 데이터를
             * 찾기 위해 사용한다.
             */
            String targetTime = null;


            /**
             * 기상청 데이터 전체 탐색
             */
            for (JsonNode item : itemList) {

                String category =
                        item.path("category").asText();

                String fcstTime =
                        item.path("fcstTime").asText();

                String fcstValue =
                        item.path("fcstValue").asText();


                /**
                 * 아직 기준 시간이 없다면
                 * 첫 번째 시간 사용
                 */
                if (targetTime == null) {

                    targetTime = fcstTime;
                }


                /**
                 * 같은 시간의 데이터만 사용
                 */
                if (!fcstTime.equals(targetTime)) {

                    continue;
                }


                /**
                 * 기온
                 */
                if ("T1H".equals(category)) {

                    temperature = fcstValue;
                }


                /**
                 * 습도
                 */
                else if ("REH".equals(category)) {

                    humidity = fcstValue;
                }


                /**
                 * 하늘 상태
                 */
                else if ("SKY".equals(category)) {

                    sky = convertSky(fcstValue);
                }


                /**
                 * 강수확률
                 */
                else if ("POP".equals(category)) {

                    precipitationProbability = fcstValue;
                }


                /**
                 * 풍속
                 */
                else if ("WSD".equals(category)) {

                    windSpeed = fcstValue;
                }
            }


            /**
             * React로 전달할 DTO 생성
             */
            return new WeatherResponse(
                    name,
                    nx,
                    ny,
                    temperature,
                    humidity,
                    sky,
                    precipitationProbability,
                    windSpeed
            );

        } catch (Exception e) {

            System.out.println(
                    "날씨 JSON 파싱 실패"
            );

            e.printStackTrace();

            throw new RuntimeException(
                    "날씨 데이터 파싱 실패",
                    e
            );
        }
    }

    /**
     * 기상청 SKY 코드를
     * 화면에 표시할 문자열로 변경한다.
     *
     * 1 = 맑음
     * 3 = 구름많음
     * 4 = 흐림
     */
    private String convertSky(String skyCode) {

        switch (skyCode) {

            case "1":
                return "맑음";

            case "3":
                return "구름많음";

            case "4":
                return "흐림";

            default:
                return "알 수 없음";
        }
    }
}

