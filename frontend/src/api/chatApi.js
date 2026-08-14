/**
 * AI 채팅 API
 *
 * React → Spring Boot
 *
 * POST /api/chat
 *     → AI에게 질문
 *
 * GET /api/chat
 *     → 내 대화방 목록 조회
 *
 * GET /api/chat/{chatId}/messages
 *     → 특정 대화방 메시지 조회
 */

/**
 * =========================================================
 * Spring Boot 서버 주소
 * =========================================================
 */
const API_BASE_URL = "http://localhost:8080";

/**
 * =========================================================
 * JWT 가져오기
 * =========================================================
 *
 * 로그인 성공 후 localStorage에 저장된 JWT를 가져온다.
 *
 * 현재 로그인 코드에서 JWT 저장 이름이
 *
 * localStorage.setItem("token", ...)
 *
 * 이라고 되어 있다는 기준이다.
 *
 * 만약 실제 저장 이름이 accessToken이라면
 * "token"을 "accessToken"으로 변경하면 된다.
 */
function getToken() {

    return localStorage.getItem("token");

}

/**
 * =========================================================
 * 인증 헤더 생성
 * =========================================================
 *
 * Spring의 JwtAuthenticationFilter는
 *
 * Authorization: Bearer JWT
 *
 * 형식의 헤더를 읽는다.
 */
function getAuthHeaders() {

    const token = getToken();

    /**
     * 기본적으로 JSON 요청을 사용한다.
     */
    const headers = {
        "Content-Type": "application/json"
    };

    /**
     * JWT가 존재하면
     * Authorization 헤더를 추가한다.
     */
    if (token) {

        headers["Authorization"] =
            `Bearer ${token}`;

    }

    return headers;

}

/**
 * =========================================================
 * AI에게 질문 보내기
 * =========================================================
 *
 * 새로운 대화:
 *
 * {
 *     "chatId": null,
 *     "message": "자바가 뭐야?"
 * }
 *
 * 기존 대화 이어가기:
 *
 * {
 *     "chatId": 1,
 *     "message": "아까 설명한 부분을 더 자세히 알려줘"
 * }
 *
 * @param {number|null} chatId 대화방 ID
 * @param {string} message 사용자 질문
 *
 * @returns {Promise} ChatResponse
 */
export async function sendChat(
    chatId,
    message
) {

    /**
     * Spring Boot POST /api/chat 호출
     */
    const response = await fetch(
        `${API_BASE_URL}/api/chat`,
        {

            /**
             * HTTP 요청 방식
             */
            method: "POST",

            /**
             * JSON + JWT 인증 헤더
             */
            headers: getAuthHeaders(),

            /**
             * 쿠키 인증도 사용하는 경우를 위해 유지
             */
            credentials: "include",

            /**
             * Spring ChatRequest DTO에 맞춰
             * JSON 데이터 생성
             */
            body: JSON.stringify({

                chatId: chatId,

                message: message

            })

        }
    );

    /**
     * 서버 요청 실패 처리
     */
    if (!response.ok) {

        throw new Error(
            `AI 채팅 요청 실패: ${response.status}`
        );

    }

    /**
     * Spring ChatResponse를 JSON으로 변환
     *
     * 예:
     *
     * {
     *     "chatId": 1,
     *     "answer": "자바는 객체지향 프로그래밍 언어입니다."
     * }
     */
    return await response.json();

}

/**
 * =========================================================
 * 내 대화방 목록 조회
 * =========================================================
 *
 * GET /api/chat
 *
 * 현재 로그인한 사용자의 대화방만 조회한다.
 *
 * @returns {Promise} 대화방 목록
 */
export async function getMyChats() {

    /**
     * Spring Boot GET /api/chat 호출
     */
    const response = await fetch(
        `${API_BASE_URL}/api/chat`,
        {

            /**
             * JWT 인증 헤더
             */
            headers: getAuthHeaders(),

            /**
             * 쿠키 인증도 함께 전달
             */
            credentials: "include"

        }
    );

    /**
     * 요청 실패 처리
     */
    if (!response.ok) {

        throw new Error(
            `대화방 목록 조회 실패: ${response.status}`
        );

    }

    /**
     * 대화방 목록 JSON 반환
     */
    return await response.json();

}

/**
 * =========================================================
 * 특정 대화방 메시지 조회
 * =========================================================
 *
 * GET /api/chat/{chatId}/messages
 *
 * 특정 대화방을 선택했을 때
 * 이전 대화 내용을 불러오는 데 사용한다.
 *
 * @param {number} chatId 조회할 대화방 ID
 *
 * @returns {Promise} 메시지 목록
 */
export async function getChatMessages(
    chatId
) {

    /**
     * Spring Boot GET
     *
     * /api/chat/{chatId}/messages
     *
     * 호출
     */
    const response = await fetch(
        `${API_BASE_URL}/api/chat/${chatId}/messages`,
        {

            /**
             * JWT 인증 헤더
             */
            headers: getAuthHeaders(),

            /**
             * 쿠키 인증도 함께 전달
             */
            credentials: "include"

        }
    );

    /**
     * 요청 실패 처리
     */
    if (!response.ok) {

        throw new Error(
            `대화 메시지 조회 실패: ${response.status}`
        );

    }

    /**
     * 메시지 목록 JSON 반환
     */
    return await response.json();

}

/**
 * =========================================================
 * 대화방 삭제
 * =========================================================
 *
 * DELETE /api/chat/{chatId}
 *
 * 현재 로그인한 사용자의 대화방을 삭제한다.
 *
 * @param {number} chatId 삭제할 대화방 ID
 * @returns {Promise}
 */
export async function deleteChat(chatId) {

    /**
     * Spring Boot의
     *
     * DELETE /api/chat/{chatId}
     *
     * 호출
     */
    const response = await fetch(
        `${API_BASE_URL}/api/chat/${chatId}`,
        {

            /**
             * HTTP 요청 방식
             */
            method: "DELETE",

            /**
             * 로그인 인증 정보 전달
             *
             * JWT 인증 방식이므로
             * Authorization 헤더도 함께 전달한다.
             */
            headers: getAuthHeaders(),

            /**
             * 현재 프로젝트의 인증 방식에 맞춰
             * 쿠키도 함께 전송한다.
             */
            credentials: "include"

        }
    );

    /**
     * 삭제 요청 실패 처리
     */
    if (!response.ok) {

        throw new Error(
            `대화방 삭제 실패: ${response.status}`
        );

    }

    /**
     * Controller에서
     *
     * ResponseEntity.noContent()
     *
     * 를 반환하므로
     * 별도의 JSON 응답을 읽지 않는다.
     */

}