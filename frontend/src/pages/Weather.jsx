import { useEffect, useRef, useState } from "react";
import api from "../api/axios";
import koreaSvg from "../assets/korea.svg?raw";
import "../styles/weather.css";


function Weather() {

    /**
     * ==========================================
     * State
     * ==========================================
     */


    /**
     * 백엔드에서 받아온
     * 17개 시·도 날씨 목록
     */
    const [weatherList, setWeatherList] =
        useState([]);


    /**
     * 현재 선택된 지역의 날씨
     */
    const [selectedWeather, setSelectedWeather] =
        useState(null);


    /**
     * 현재 선택한 SVG 지역의 id
     *
     * 예:
     * 서울특별시
     * 인천광역시
     * 경기도
     */
    const [selectedRegionId, setSelectedRegionId] =
        useState("");

    /**
     * ==========================================
     * 날씨 상태별 이모지
     * ==========================================
     */
    const getWeatherEmoji = (sky) => {

        switch (sky) {

            case "맑음":
                return "☀️";

            case "구름많음":
                return "⛅";

            case "흐림":
                return "☁️";

            default:
                return "🌤️";
        }
    };

    /**
     * ==========================================
     * SVG 지역별 실제 화면 위치
     * ==========================================
     *
     * SVG path의 실제 위치를 계산해서
     * 지역명 / 이모지 / 기온을 올릴 때 사용한다.
     */
    const [regionLabelPositions, setRegionLabelPositions] =
        useState({});

    /**
     * ==========================================
     * 화면에 표시할 현재 기준 시각
     * ==========================================
     *
     * 예:
     * 2026. 08. 14. 11:30
     */
    const [currentTime, setCurrentTime] =
        useState(new Date());

    /**
     * 로딩 상태
     */
    const [loading, setLoading] =
        useState(true);


    /**
     * 오류 메시지
     */
    const [error, setError] =
        useState("");


    /**
     * ==========================================
     * SVG 지도 Ref
     * ==========================================
     *
     * SVG 내부 path에 접근할 때 사용한다.
     */
    const mapRef =
        useRef(null);



    /**
     * ==========================================
     * SVG 지역명
     * →
     * 백엔드 지역명 연결
     * ==========================================
     */
    const regionNameMap = {

        "서울특별시": "서울",
        "부산광역시": "부산",
        "대구광역시": "대구",
        "인천광역시": "인천",
        "광주광역시": "광주",
        "대전광역시": "대전",
        "울산광역시": "울산",
        "세종특별자치시": "세종",
        "경기도": "경기",
        "강원도": "강원",
        "충청북도": "충북",
        "충청남도": "충남",
        "전라북도": "전북",
        "전라남도": "전남",
        "경상북도": "경북",
        "경상남도": "경남",
        "제주특별자치도": "제주"
    };

    /**
     * ==========================================
     * 지도 위 지역별 라벨 위치 보정값
     * ==========================================
     *
     * SVG path의 실제 중앙 위치를 기준으로 하고,
     * 서로 겹치거나 너무 붙어 있는 지역만
     * 조금씩 이동한다.
     *
     * x
     * → 양수 : 오른쪽
     * → 음수 : 왼쪽
     *
     * y
     * → 양수 : 아래
     * → 음수 : 위
     */
    /**
     * ==========================================
     * 지도 위 지역별 날씨 버튼 위치 보정
     * ==========================================
     *
     * 현재 지도 크기와 좌우 레이아웃은 그대로 유지하고
     * 지역 버튼 위치만 보기 좋게 조정합니다.
     *
     * x
     *  + : 오른쪽 이동
     *  - : 왼쪽 이동
     *
     * y
     *  + : 아래 이동
     *  - : 위 이동
     *
     * ※ 지도 크기 / 상세 카드 크기는 건드리지 않습니다.
     */
    const regionLabelOffsets = {

        /*
         * ==========================================
         * 수도권
         * ==========================================
         */

        인천: {
            x: 50,
            y: 30
        },

        서울: {
            x: 20,
            y: -20
        },

        경기: {
            x: 0,
            y: 40
        },


        /*
         * ==========================================
         * 강원권
         * ==========================================
         */

        강원: {
            x: 5,
            y: 10
        },


        /*
         * ==========================================
         * 충청권
         * ==========================================
         */

        충남: {
            x: -45,
            y: -20
        },

        세종: {
            x: -5,
            y: -20
        },

        대전: {
            x: 0,
            y: 20
        },

        충북: {
            x: 10,
            y: -40
        },


        /*
         * ==========================================
         * 전라권
         * ==========================================
         */

        전북: {
            x: -5,
            y: 5
        },

        광주: {
            /*
             * 현재 화면에서 너무 왼쪽으로 빠져 있어서
             * 오른쪽으로 이동
             */
            x: -40,
            y: -5
        },

        전남: {
            x: 70,
            y: -10
        },


        /*
         * ==========================================
         * 경상권
         * ==========================================
         */

        경북: {
            x: -100,
            y: 10
        },

        대구: {
            x: 50,
            y: -20
        },

        경남: {
            x: -30,
            y: -10
        },

        울산: {
            x: 35,
            y: 0
        },

        부산: {
            x: 30,
            y: 15
        },


        /*
         * ==========================================
         * 제주
         * ==========================================
         */

        제주: {
            x: 0,
            y: -30
        }
    };

    /**
     * ==========================================
     * 날씨 API 호출
     * ==========================================
     *
     * 처음 페이지에 들어오면 즉시 조회하고,
     * 이후 30분마다 최신 날씨를 다시 받아온다.
     */
    useEffect(() => {


        /**
         * Spring Boot 날씨 API 호출
         */
        const loadWeather = async () => {

            try {

                /**
                 * 로딩 시작
                 */
                setLoading(true);


                /**
                 * 기존 오류 메시지 초기화
                 */
                setError("");


                /**
                 * Spring Boot
                 *
                 * GET /api/weather/all
                 */
                const response =
                    await api.get(
                        "/api/weather/all"
                    );


                /**
                 * 백엔드에서 받아온
                 * 최신 날씨 목록
                 */
                const newWeatherList =
                    response.data;


                /**
                 * 최신 날씨 목록 저장
                 */
                setWeatherList(
                    newWeatherList
                );


                /**
                 * ==========================================
                 * 선택 지역 유지
                 * ==========================================
                 *
                 * 처음 접속:
                 * 첫 번째 지역을 기본 선택
                 *
                 * 이후 자동 갱신:
                 * 기존에 선택한 지역의 최신 날씨를 유지
                 */
                setSelectedWeather(
                    (previousSelectedWeather) => {


                        /**
                         * 아직 선택된 지역이 없다면
                         * 첫 번째 지역을 기본 선택한다.
                         */
                        if (!previousSelectedWeather) {

                            return newWeatherList.length > 0
                                ? newWeatherList[0]
                                : null;
                        }


                        /**
                         * 새 목록에서
                         * 기존 선택 지역을 다시 찾는다.
                         */
                        const updatedWeather =
                            newWeatherList.find(
                                (weather) =>
                                    weather.name ===
                                    previousSelectedWeather.name
                            );


                        /**
                         * 최신 데이터가 있으면 최신 데이터 사용
                         *
                         * 없다면 기존 데이터 유지
                         */
                        return updatedWeather
                            ?? previousSelectedWeather;
                    }
                );


            } catch (error) {


                /**
                 * 개발자 콘솔 오류
                 */
                console.error(
                    "날씨 조회 실패",
                    error
                );


                /**
                 * 사용자 화면 오류 메시지
                 */
                setError(
                    "날씨 정보를 불러오지 못했습니다."
                );


            } finally {


                /**
                 * 로딩 종료
                 */
                setLoading(false);
            }
        };



        /**
         * ==========================================
         * 최초 조회
         * ==========================================
         */
        void loadWeather();



        /**
         * ==========================================
         * 30분 자동 갱신
         * ==========================================
         */
        const interval =
            setInterval(
                () => {

                    console.log(
                        "30분 자동 날씨 갱신"
                    );

                    void loadWeather();

                },

                30 * 60 * 1000
            );



        /**
         * 페이지를 벗어나면
         * interval 제거
         */
        return () => {

            clearInterval(
                interval
            );
        };


    }, []);



    /**
     * ==========================================
     * 선택한 지도 지역 색상 변경
     * ==========================================
     */
    useEffect(() => {


        /**
         * SVG가 아직 없다면 종료
         */
        if (!mapRef.current) {

            return;
        }


        /**
         * SVG 안의 모든 지역 path
         */
        const paths =
            mapRef.current.querySelectorAll(
                "path"
            );


        /**
         * 전체 지역 기본 색상
         */
        paths.forEach(
            (path) => {

                path.style.fill =
                    "#dddddd";
            }
        );


        /**
         * 선택한 지역이 없으면 종료
         */
        if (!selectedRegionId) {

            return;
        }


        /**
         * 선택한 지역의 path 찾기
         */
        const selectedPath =
            Array.from(paths).find(
                (path) =>
                    path.getAttribute("id") ===
                    selectedRegionId
            );


        /**
         * 선택 지역 색상 변경
         */
        if (selectedPath) {

            selectedPath.style.fill =
                "#4f8cff";
        }


    }, [selectedRegionId]);

    /**
     * ==========================================
     * SVG 지역별 실제 위치 계산
     * ==========================================
     *
     * 기존처럼 left / top을 직접 하드코딩하지 않고
     * 각 SVG path의 실제 화면 위치를 구한다.
     *
     * 지도 크기가 변경되어도
     * 실제 지역 위치를 다시 계산하기 때문에
     * 라벨 위치가 훨씬 자연스럽다.
     */
    useEffect(() => {

        if (!mapRef.current) {
            return;
        }


        /**
         * SVG 지도
         */
        const svg =
            mapRef.current.querySelector("svg");


        if (!svg) {
            return;
        }


        /**
         * 현재 지도 컨테이너의 위치
         */
        const containerRect =
            mapRef.current.getBoundingClientRect();


        /**
         * 계산된 지역별 위치
         */
        const positions = {};


        /**
         * SVG의 모든 지역 path
         */
        const paths =
            svg.querySelectorAll("path");


        paths.forEach((path) => {

            /**
             * SVG path id
             *
             * 예:
             * 서울특별시
             * 경기도
             * 강원도
             */
            const regionId =
                path.getAttribute("id");


            if (!regionId) {
                return;
            }


            /**
             * SVG 지역명
             * →
             * 백엔드 지역명
             *
             * 서울특별시 → 서울
             */
            const weatherName =
                regionNameMap[regionId];


            if (!weatherName) {
                return;
            }


            /**
             * 해당 SVG path의
             * 실제 브라우저 화면 위치
             */
            const pathRect =
                path.getBoundingClientRect();


            /**
             * path 중앙 좌표 계산
             */
            const centerX =
                pathRect.left
                - containerRect.left
                + pathRect.width / 2;


            const centerY =
                pathRect.top
                - containerRect.top
                + pathRect.height / 2;


            /**
             * 해당 지역 위치 저장
             */
            positions[weatherName] = {
                left: centerX,
                top: centerY
            };
        });


        /**
         * 계산된 좌표 저장
         */
        setRegionLabelPositions(
            positions
        );

    }, [weatherList]);

    /**
     * ==========================================
     * 현재 시각 자동 갱신
     * ==========================================
     *
     * 화면에 표시되는 기준 시각을
     * 1분마다 갱신한다.
     *
     * 날씨 API 호출 주기와는 별개다.
     */
    useEffect(() => {

        const timer = setInterval(
            () => {
                setCurrentTime(new Date());
            },
            60 * 1000
        );

        return () => {
            clearInterval(timer);
        };

    }, []);


    /**
     * ==========================================
     * 로딩 화면
     * ==========================================
     */
    if (loading) {

        return (

            <div className="weather-message">
                날씨 정보를 불러오는 중...
            </div>

        );
    }



    /**
     * ==========================================
     * 오류 화면
     * ==========================================
     */
    if (error) {

        return (

            <div className="weather-message weather-error">
                {error}
            </div>

        );
    }



    /**
     * ==========================================
     * 화면
     * ==========================================
     */
    return (

        <div className="weather-page">


            {/*
             * ==========================================
             * 페이지 제목
             * ==========================================
             */}
            <div className="weather-header">
                <h1 className="weather-title">
                    현재 날씨
                </h1>

                <p className="weather-description">
                    전국 17개 시·도의 현재 날씨를 확인해보세요.
                </p>

                <p className="weather-update-time">
                    {currentTime.toLocaleString("ko-KR", {
                        year: "numeric",
                        month: "2-digit",
                        day: "2-digit",
                        hour: "2-digit",
                        minute: "2-digit"
                    })} 기준
                </p>

            </div>

            {/*
             * ==========================================
             * 지도 + 상세 날씨
             * ==========================================
             */}
            <div className="weather-content">





                 {/*
                 * ==========================================
                 * 지도 + 지역별 날씨 표시 영역
                 * ==========================================
                 *
                 * SVG 지도 위에 날씨 정보를 올리기 위해
                 * position 기준이 되는 컨테이너를 만든다.
                 */}
                 <div className="weather-map-container">


                {/*
                 * ==========================================
                 * SVG 대한민국 지도
                 * ==========================================
                 *
                 * 지도 자체는 클릭하지 않는다.
                 *
                 * 역할:
                 *
                 * 1. 대한민국 17개 시·도 영역 표시
                 * 2. 각 지역 path의 실제 위치 계산
                 * 3. 지도 위 날씨 버튼 위치의 기준으로 사용
                 *
                 * 실제 지역 선택은
                 * 지도 위의 날씨 버튼을 클릭해서 처리한다.
                 */}
                 <div
                     /**
                      * SVG 내부의 각 지역 path 위치를
                      * 계산하기 위해 사용하는 ref
                      *
                      * 삭제하면 지도 위 날씨 버튼의
                      * 자동 위치 계산이 동작하지 않는다.
                      */
                     ref={mapRef}

                     /**
                      * korea.svg 파일 내용을
                      * HTML 안에 직접 삽입한다.
                      */
                     dangerouslySetInnerHTML={{
                         __html: koreaSvg
                     }}

                     /**
                      * SVG 지도 스타일
                      */
                     className="weather-map"
                 />


                    {/*
                     * ==========================================
                     * 지도 위 지역별 날씨 버튼
                     * ==========================================
                     *
                     * 백엔드에서 받아온 17개 지역 날씨를 반복하면서
                     * SVG 지도 위에 각각의 날씨 버튼을 표시한다.
                     *
                     * 버튼 형태:
                     *
                     * ┌──────────────┐
                     * │     서울      │
                     * │   ☁️   25°    │
                     * └──────────────┘
                     */}
                    {weatherList.map((weather) => {

                        /**
                         * SVG path를 기준으로 자동 계산된
                         * 현재 지역의 위치를 가져온다.
                         *
                         * 예:
                         * 서울 → 서울 SVG path의 위치
                         * 강원 → 강원 SVG path의 위치
                         */
                        const position = regionLabelPositions[weather.name];


                        /**
                         * SVG에서 해당 지역의 위치를
                         * 찾지 못한 경우에는 버튼을 표시하지 않는다.
                         */
                        if (!position) {
                            return null;
                        }


                        /**
                         * ==========================================
                         * 지역별 위치 보정값
                         * ==========================================
                         *
                         * SVG path의 중앙 위치를 그대로 사용하면
                         * 서울 / 인천 / 세종 / 대전처럼
                         * 작은 지역의 버튼이 서로 겹칠 수 있다.
                         *
                         * regionLabelOffsets에 설정한 x, y 값을 이용해서
                         * 해당 지역의 버튼 위치를 조금씩 이동시킨다.
                         *
                         * 보정값이 없는 지역은
                         * x: 0, y: 0을 사용한다.
                         */
                        const offset = regionLabelOffsets[weather.name] ?? {
                            x: 0,
                            y: 0
                        };


                        /**
                         * ==========================================
                         * 백엔드 지역명 → SVG 지역 id 찾기
                         * ==========================================
                         *
                         * 백엔드에서는:
                         * 서울
                         * 경기
                         * 강원
                         *
                         * SVG에서는:
                         * 서울특별시
                         * 경기도
                         * 강원도
                         *
                         * 형태로 이름이 다르기 때문에
                         * regionNameMap을 이용해서 SVG id를 찾는다.
                         *
                         * 예:
                         * 서울 → 서울특별시
                         */
                        const regionId = Object.keys(regionNameMap).find(
                            (key) => regionNameMap[key] === weather.name
                        );


                        return (

                            /**
                             * ==========================================
                             * 지역별 날씨 버튼
                             * ==========================================
                             *
                             * 지도 위에 absolute 방식으로 배치된다.
                             *
                             * 버튼을 클릭하면:
                             *
                             * 1. 오른쪽 상세 날씨가 변경되고
                             * 2. 해당 SVG 지역도 선택 상태로 변경된다.
                             */
                            <button
                                key={weather.name}
                                type="button"

                                /**
                                 * 현재 선택된 지역이면
                                 * active 클래스를 추가한다.
                                 *
                                 * 선택 전:
                                 * map-weather-button
                                 *
                                 * 선택 후:
                                 * map-weather-button active
                                 */
                                className={
                                    selectedWeather?.name === weather.name
                                        ? "map-weather-button active"
                                        : "map-weather-button"
                                }

                                /**
                                 * SVG path에서 자동 계산한 위치에
                                 * 지역별 보정값을 더해서
                                 * 최종 버튼 위치를 결정한다.
                                 */
                                style={{
                                    left: `${position.left + offset.x}px`,
                                    top: `${position.top + offset.y}px`
                                }}

                                /**
                                 * ==========================================
                                 * 날씨 버튼 클릭
                                 * ==========================================
                                 */
                                onClick={() => {

                                    /**
                                     * 오른쪽 상세 날씨를
                                     * 클릭한 지역의 날씨로 변경한다.
                                     */
                                    setSelectedWeather(weather);


                                    /**
                                     * SVG 지역 id를 찾았다면
                                     * 지도에서 해당 지역도 선택한다.
                                     *
                                     * selectedRegionId가 변경되면
                                     * 기존에 만들어둔 useEffect에서
                                     * 해당 SVG path의 색상을 변경한다.
                                     */
                                    if (regionId) {
                                        setSelectedRegionId(regionId);
                                    }
                                }}
                            >

                                {/*
             * ==========================================
             * 첫 번째 줄
             * 지역명
             * ==========================================
             *
             * 예:
             * 서울
             */}
                                <span className="map-weather-button-name">
                {weather.name}
            </span>


                                {/*
             * ==========================================
             * 두 번째 줄
             * 날씨 이모지 + 현재 기온
             * ==========================================
             *
             * 예:
             * ☁️ 25°
             */}
                                <span className="map-weather-button-info">

                {/*
                 * 현재 하늘 상태에 맞는
                 * 날씨 이모지를 표시한다.
                 *
                 * 맑음     → ☀️
                 * 구름많음 → ⛅
                 * 흐림     → ☁️
                 */}
                                    <span className="map-weather-button-emoji">
                    {getWeatherEmoji(weather.sky)}
                </span>


                                    {/*
                 * 현재 기온
                 */}
                                    <strong>
                    {weather.temperature}°
                </strong>

            </span>

                            </button>
                        );
                    })}


                </div>



                {/*
                 * ==========================================
                 * 오른쪽
                 * 선택한 지역 날씨 상세
                 * ==========================================
                 */}
                <div className="weather-detail">

                    {selectedWeather ? (

                        <>

                            {/*
             * 지역명
             */}
                            <div className="weather-region-header">

                <span className="weather-location-icon">
                    📍
                </span>

                                <h2 className="weather-region-name">
                                    {selectedWeather.name}
                                </h2>

                            </div>


                            {/*
             * 메인 날씨
             *
             * 날씨 아이콘
             * 현재 기온
             * 하늘 상태
             */}
                            <div className="weather-main">

                                <div className="weather-emoji">
                                    {getWeatherEmoji(selectedWeather.sky)}
                                </div>

                                <div className="weather-temperature">
                                    {selectedWeather.temperature}℃
                                </div>

                                <div className="weather-sky">
                                    {selectedWeather.sky}
                                </div>

                            </div>


                            {/*
             * 세부 날씨 정보
             */}
                            <div className="weather-info-list">

                                <div className="weather-info-row">

                    <span className="weather-info-label">
                        💧 습도
                    </span>

                                    <strong>
                                        {selectedWeather.humidity}%
                                    </strong>

                                </div>


                                <div className="weather-info-row">

                    <span className="weather-info-label">
                        ☔ 강수확률
                    </span>

                                    <strong>
                                        {selectedWeather.precipitationProbability}%
                                    </strong>

                                </div>


                                <div className="weather-info-row">

                    <span className="weather-info-label">
                        💨 풍속
                    </span>

                                    <strong>
                                        {selectedWeather.windSpeed} m/s
                                    </strong>

                                </div>

                            </div>

                        </>

                    ) : (

                        <div className="weather-empty">
                            지역을 선택해주세요.
                        </div>

                    )}

                </div>


            </div>

            {/*
 * ==========================================
 * 전국 날씨 요약
 * ==========================================
 *
 * 백엔드에서 받아온 17개 지역 날씨를
 * 카드 형태로 한 번 더 보여준다.
 *
 * 지도 위치와는 별개 영역이므로
 * 기존 지도 버튼 위치에는 영향을 주지 않는다.
 */}
            <section className="weather-summary-section">

                {/*
     * 섹션 제목
     */}
                <div className="weather-summary-header">

                    <h2>
                        전국 날씨
                    </h2>

                    <p>
                        지역별 현재 날씨를 한눈에 확인하세요.
                    </p>

                </div>


                {/*
     * 17개 지역 날씨 카드
     */}
                <div className="weather-summary-grid">

                    {weatherList.map((weather) => (

                        <button
                            key={weather.name}
                            type="button"
                            className={
                                selectedWeather?.name === weather.name
                                    ? "weather-summary-card active"
                                    : "weather-summary-card"
                            }

                            /**
                             * 요약 카드 클릭 시
                             * 오른쪽 상세 날씨도 같은 지역으로 변경
                             */
                            onClick={() => {

                                setSelectedWeather(weather);

                                /**
                                 * 백엔드 지역명에 대응되는
                                 * SVG 지역 id를 찾는다.
                                 */
                                const regionId = Object.keys(regionNameMap).find(
                                    (key) => regionNameMap[key] === weather.name
                                );

                                /**
                                 * 지도 선택 색상도 같이 변경
                                 */
                                if (regionId) {
                                    setSelectedRegionId(regionId);
                                }
                            }}
                        >

                            {/*
                 * 지역명
                 */}
                            <span className="weather-summary-name">
                    {weather.name}
                </span>


                            {/*
                 * 날씨 이모지
                 */}
                            <span className="weather-summary-emoji">
                    {getWeatherEmoji(weather.sky)}
                </span>


                            {/*
                 * 현재 기온
                 */}
                            <strong className="weather-summary-temperature">
                                {weather.temperature}°
                            </strong>


                            {/*
                 * 하늘 상태
                 */}
                            <span className="weather-summary-sky">
                    {weather.sky}
                </span>

                        </button>

                    ))}

                </div>

            </section>
        </div>



    );
}


export default Weather;