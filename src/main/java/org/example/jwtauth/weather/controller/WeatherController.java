package org.example.jwtauth.weather.controller;

import org.example.jwtauth.weather.dto.WeatherResponse;
import org.example.jwtauth.weather.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

/**
 * 날씨 API Controller
 *
 * React에서 날씨 정보를 요청하면
 * WeatherService를 통해 기상청 API를 호출한다.
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    /**
     * 날씨 API Service
     */
    private final WeatherService weatherService;

    /**
     * 생성자 주입
     */
    public WeatherController(
            WeatherService weatherService
    ) {

        this.weatherService = weatherService;
    }

    /**
     * 날씨 조회
     *
     * 예:
     *
     * GET
     * /api/weather
     * ?baseDate=20260812
     * &baseTime=1100
     * &nx=60
     * &ny=127
     *
     * @param baseDate 발표 날짜
     * @param baseTime 발표 시간
     * @param nx 격자 X 좌표
     * @param ny 격자 Y 좌표
     *
     * @return 기상청 JSON 응답
     */
    @GetMapping
    public String getWeather(
            @RequestParam String baseDate,
            @RequestParam String baseTime,
            @RequestParam int nx,
            @RequestParam int ny
    ) {

        return weatherService.getWeather(
                baseDate,
                baseTime,
                nx,
                ny
        );
    }

    /**
     * 여러 지역의 현재 날씨 조회
     *
     * React에서
     *
     * GET /api/weather/all
     *
     * 요청하면
     * WeatherService가 여러 지역의 날씨를 조회하고
     * React에서 사용하기 편한 형태로 반환한다.
     */
    @GetMapping("/all")
    public List<WeatherResponse> getAllWeather() {

        return weatherService.getAllWeather();
    }
}