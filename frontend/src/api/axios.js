import axios from "axios";

/**
 * ==========================================
 * Axios 기본 설정
 * ==========================================
 *
 * API 주소를 localhost로 직접 고정하지 않습니다.
 *
 * React에서는 항상:
 *
 * /api/auth/login
 * /api/weather/all
 * /api/board
 *
 * 형태로 요청합니다.
 *
 * 개발 환경:
 * Vite Proxy
 * /api → http://localhost:8080
 *
 * 운영 환경:
 * Nginx
 * /api → Spring Boot
 */
const api = axios.create({
    baseURL: "",
});


/**
 * ==========================================
 * 요청 인터셉터
 * ==========================================
 *
 * localStorage에 JWT가 존재하면
 * 모든 API 요청에 자동으로
 * Authorization 헤더를 추가합니다.
 */
api.interceptors.request.use(
    (config) => {

        const token =
            localStorage.getItem("token");

        if (token) {
            config.headers.Authorization =
                `Bearer ${token}`;
        }

        return config;
    }
);


/**
 * ==========================================
 * 응답 인터셉터
 * ==========================================
 *
 * 인증 실패 또는 JWT 만료 시
 * 저장된 토큰을 제거하고
 * 로그인 페이지로 이동합니다.
 */
api.interceptors.response.use(
    (response) => {

        return response;
    },

    (error) => {

        if (
            error.response &&
            (
                error.response.status === 401 ||
                error.response.status === 403
            )
        ) {

            localStorage.removeItem("token");

            window.location.href =
                "/login";
        }

        return Promise.reject(error);
    }
);


export default api;