package org.example.jwtauth.weather.dto;

/**
 * React로 전달할 현재 날씨 정보
 *
 * 기상청에서 받은 수많은 데이터 중
 * 화면에 필요한 데이터만 담는다.
 */
public class WeatherResponse {

    /**
     * 지역명
     */
    private String name;

    /**
     * 기상청 격자 X
     */
    private int nx;

    /**
     * 기상청 격자 Y
     */
    private int ny;

    /**
     * 현재 기온
     */
    private String temperature;

    /**
     * 현재 습도
     */
    private String humidity;

    /**
     * 하늘 상태
     *
     * 1 = 맑음
     * 3 = 구름많음
     * 4 = 흐림
     */
    private String sky;

    /**
     * 강수확률
     */
    private String precipitationProbability;

    /**
     * 풍속
     */
    private String windSpeed;


    /**
     * 기본 생성자
     */
    public WeatherResponse() {
    }


    /**
     * 전체 생성자
     */
    public WeatherResponse(
            String name,
            int nx,
            int ny,
            String temperature,
            String humidity,
            String sky,
            String precipitationProbability,
            String windSpeed
    ) {
        this.name = name;
        this.nx = nx;
        this.ny = ny;
        this.temperature = temperature;
        this.humidity = humidity;
        this.sky = sky;
        this.precipitationProbability = precipitationProbability;
        this.windSpeed = windSpeed;
    }


    public String getName() {
        return name;
    }

    public int getNx() {
        return nx;
    }

    public int getNy() {
        return ny;
    }

    public String getTemperature() {
        return temperature;
    }

    public String getHumidity() {
        return humidity;
    }

    public String getSky() {
        return sky;
    }

    public String getPrecipitationProbability() {
        return precipitationProbability;
    }

    public String getWindSpeed() {
        return windSpeed;
    }
}