import { useEffect, useState } from "react";

import {
    sendChat,
    getMyChats,
    getChatMessages,
    deleteChat
} from "../api/chatApi";

import "../styles/common.css";
import "../styles/aichat.css";

/**
 * AI 채팅 페이지
 *
 * 담당 기능
 *
 * 1. 대화방 목록 조회
 * 2. 대화방 선택
 * 3. 이전 대화 내용 조회
 * 4. 새로운 질문 전송
 * 5. AI 답변 출력
 * 6. 새로운 대화 시작
 * 7. 대화방 삭제
 */
function AIChat() {

    /**
     * =========================================================
     * 상태 관리
     * =========================================================
     */

    /**
     * 사용자의 질문
     */
    const [question, setQuestion] = useState("");

    /**
     * 현재 대화에 표시할 메시지 목록
     *
     * 예:
     *
     * [
     *     {
     *         id: 1,
     *         role: "USER",
     *         content: "자바가 뭐야?"
     *     },
     *     {
     *         id: 2,
     *         role: "ASSISTANT",
     *         content: "자바는..."
     *     }
     * ]
     */
    const [messages, setMessages] = useState([]);

    /**
     * 내 대화방 목록
     */
    const [chats, setChats] = useState([]);

    /**
     * 현재 선택된 대화방 ID
     *
     * null이면 새로운 대화 상태
     */
    const [currentChatId, setCurrentChatId] = useState(null);

    /**
     * AI가 답변하는 동안 표시할 로딩 상태
     */
    const [loading, setLoading] = useState(false);


    /**
     * =========================================================
     * 처음 페이지에 들어왔을 때
     * 대화방 목록 조회
     * =========================================================
     */
    useEffect(() => {

        loadChats();

    }, []);


    /**
     * =========================================================
     * 내 대화방 목록 조회
     * =========================================================
     */
    const loadChats = async () => {

        try {

            /**
             * Spring Boot
             *
             * GET /api/chat
             *
             * 호출
             */
            const data = await getMyChats();

            /**
             * 대화방 목록 저장
             */
            setChats(data);

        } catch (error) {

            console.error(
                "대화방 목록 조회 실패:",
                error
            );

            alert(
                "대화방 목록을 불러오지 못했습니다."
            );
        }
    };


    /**
     * =========================================================
     * 특정 대화방 선택
     * =========================================================
     *
     * 왼쪽 목록에서 대화방을 클릭하면 실행된다.
     *
     * 예:
     *
     * chatId = 5
     *
     * → GET /api/chat/5/messages
     *
     * → 이전 대화 내용 화면에 출력
     */
    const handleSelectChat = async (chatId) => {

        try {

            /**
             * 현재 선택된 대화방 ID 변경
             */
            setCurrentChatId(chatId);

            /**
             * 이전 메시지 조회
             */
            const data =
                await getChatMessages(chatId);

            /**
             * 메시지 화면에 표시
             */
            setMessages(data);

            /**
             * 질문 입력창 초기화
             */
            setQuestion("");

        } catch (error) {

            console.error(
                "대화 내용 조회 실패:",
                error
            );

            alert(
                "대화 내용을 불러오지 못했습니다."
            );
        }
    };


    /**
     * =========================================================
     * 새로운 대화 시작
     * =========================================================
     *
     * 새로운 대화를 시작하면
     *
     * chatId = null
     *
     * 상태로 만든다.
     */
    const handleNewChat = () => {

        /**
         * 현재 대화방 선택 해제
         */
        setCurrentChatId(null);

        /**
         * 기존 메시지 제거
         */
        setMessages([]);

        /**
         * 질문 입력창 초기화
         */
        setQuestion("");
    };


    /**
     * =========================================================
     * AI에게 질문
     * =========================================================
     */
    const askAI = async () => {

        /**
         * 빈 질문 방지
         */
        if (!question.trim()) {

            alert(
                "질문을 입력하세요."
            );

            return;
        }


        /**
         * AI 답변을 기다리는 동안
         * 중복 요청 방지
         */
        if (loading) {

            return;
        }


        try {

            /**
             * 로딩 시작
             */
            setLoading(true);


            /**
             * 사용자가 입력한 질문
             */
            const userQuestion =
                question.trim();


            /**
             * 화면에 사용자 질문을 먼저 추가한다.
             *
             * 이렇게 하면 AI 응답을 기다리는 동안에도
             * 사용자가 입력한 질문이 화면에 표시된다.
             */
            setMessages((prev) => [

                ...prev,

                {
                    id:
                        `user-${Date.now()}`,

                    role: "USER",

                    content:
                    userQuestion
                }

            ]);


            /**
             * 질문 입력창 초기화
             */
            setQuestion("");


            /**
             * Spring Boot에 질문 전달
             *
             * currentChatId가
             *
             * null
             * → 새로운 대화
             *
             * 5
             * → 5번 대화 이어가기
             */
            const data =
                await sendChat(
                    currentChatId,
                    userQuestion
                );


            /**
             * 서버에서 반환한 chatId
             *
             * 새로운 대화였다면
             *
             * null → 5
             *
             * 처럼 새로운 ID가 생성된다.
             */
            setCurrentChatId(
                data.chatId
            );


            /**
             * AI 답변을 화면에 추가
             */
            setMessages((prev) => [

                ...prev,

                {
                    id:
                        `assistant-${Date.now()}`,

                    role: "ASSISTANT",

                    content:
                    data.answer
                }

            ]);


            /**
             * 대화방 목록 다시 조회
             *
             * 새로운 대화방이 생성됐거나
             * updatedAt이 변경됐기 때문에
             * 목록을 다시 가져온다.
             */
            await loadChats();

        } catch (error) {

            console.error(
                "AI 채팅 실패:",
                error
            );

            alert(
                "AI 응답을 가져오지 못했습니다."
            );

        } finally {

            /**
             * 로딩 종료
             */
            setLoading(false);
        }
    };


    /**
     * =========================================================
     * 대화방 삭제
     * =========================================================
     *
     * 왼쪽 대화방 목록의
     * "삭제" 버튼을 누르면 실행된다.
     */
    const handleDeleteChat = async (chatId) => {

        /**
         * 실수로 삭제하는 것을 방지한다.
         */
        const confirmed =
            window.confirm(
                "이 대화방을 삭제하시겠습니까?"
            );


        /**
         * 취소한 경우
         */
        if (!confirmed) {

            return;
        }


        try {

            /**
             * Spring Boot에 삭제 요청
             *
             * DELETE /api/chat/{chatId}
             */
            await deleteChat(chatId);


            /**
             * 삭제한 대화방이
             * 현재 보고 있던 대화인지 확인
             */
            if (
                currentChatId === chatId
            ) {

                /**
                 * 현재 대화방 선택 해제
                 */
                setCurrentChatId(null);

                /**
                 * 화면의 메시지 초기화
                 */
                setMessages([]);

                /**
                 * 질문 입력창 초기화
                 */
                setQuestion("");
            }


            /**
             * 대화방 목록 다시 조회
             *
             * 삭제된 대화방이 화면에서 사라진다.
             */
            await loadChats();

        } catch (error) {

            console.error(
                "대화방 삭제 실패:",
                error
            );

            alert(
                "대화방을 삭제하지 못했습니다."
            );
        }
    };


    /**
     * =========================================================
     * 화면
     * =========================================================
     */
    return (

        <div className="container">

            {/* 페이지 제목 */}
            <h2 className="page-title">

                AI 채팅

            </h2>


            {/* =================================================
                AI 채팅 전체 영역
                ================================================= */}
            <div className="ai-chat-layout">


                {/* =================================================
                    왼쪽 대화방 목록
                    ================================================= */}
                <div className="chat-sidebar">

                    {/* 대화 목록 제목 */}
                    <div className="chat-sidebar-header">

                        <h3>
                            대화 목록
                        </h3>


                        {/* 새 대화 버튼 */}
                        <button
                            type="button"
                            className="btn"
                            onClick={handleNewChat}
                        >

                            + 새 대화

                        </button>

                    </div>


                    {/* 대화방 목록 */}
                    <div className="chat-room-list">

                        {

                            chats.length === 0

                                ?

                                (
                                    <p>
                                        아직 대화가 없습니다.
                                    </p>
                                )

                                :

                                chats.map((chat) => (

                                    <div
                                        key={chat.id}
                                        className={
                                            currentChatId === chat.id
                                                ? "chat-room-item active"
                                                : "chat-room-item"
                                        }
                                    >

                                        {/* 대화방 선택 버튼 */}
                                        <button
                                            type="button"
                                            className="chat-room-title"
                                            onClick={() =>
                                                handleSelectChat(
                                                    chat.id
                                                )
                                            }
                                        >

                                            {
                                                chat.title
                                            }

                                        </button>


                                        {/* 삭제 버튼 */}
                                        <button
                                            type="button"
                                            className="chat-room-delete"
                                            onClick={() =>
                                                handleDeleteChat(
                                                    chat.id
                                                )
                                            }
                                        >

                                            삭제

                                        </button>

                                    </div>

                                ))

                        }

                    </div>

                </div>


                {/* =================================================
                    오른쪽 채팅 영역
                    ================================================= */}
                <div className="chat-main">


                    {/* 현재 대화 제목 */}
                    <div className="chat-main-header">

                        <h3>

                            {

                                currentChatId === null

                                    ?

                                    "새 대화"

                                    :

                                    (
                                        chats.find(
                                            (chat) =>
                                                chat.id ===
                                                currentChatId
                                        )?.title
                                        || "AI 채팅"
                                    )

                            }

                        </h3>

                    </div>


                    {/* =================================================
                        대화 메시지 영역
                        ================================================= */}
                    <div className="chat-message-area">

                        {

                            messages.length === 0

                                ?

                                (
                                    <div className="chat-empty">

                                        <p>
                                            AI에게 질문해보세요.
                                        </p>

                                    </div>
                                )

                                :

                                messages.map((message) => (

                                    <div
                                        key={message.id}
                                        className={
                                            message.role === "USER"
                                                ? "chat-message user"
                                                : "chat-message assistant"
                                        }
                                    >

                                        {/* 메시지 역할 */}
                                        <div className="chat-message-role">

                                            {
                                                message.role === "USER"
                                                    ? "나"
                                                    : "AI"
                                            }

                                        </div>


                                        {/* 메시지 내용 */}
                                        <div className="chat-message-content">

                                            {
                                                message.content
                                            }

                                        </div>

                                    </div>

                                ))

                        }


                        {/* AI 답변을 기다리는 동안 표시 */}
                        {

                            loading && (

                                <div className="chat-message assistant">

                                    <div className="chat-message-role">

                                        AI

                                    </div>

                                    <div className="chat-message-content">

                                        답변을 작성하고 있습니다...

                                    </div>

                                </div>

                            )

                        }

                    </div>


                    {/* =================================================
                        질문 입력 영역
                        ================================================= */}
                    <div className="chat-input-box">

                        <textarea

                            className="chat-textarea"

                            placeholder="AI에게 질문해보세요."

                            rows={4}

                            value={question}

                            disabled={loading}

                            onChange={(e) =>
                                setQuestion(
                                    e.target.value
                                )
                            }

                        />


                        {/* 질문 버튼 */}
                        <button

                            type="button"

                            className="btn"

                            disabled={loading}

                            onClick={askAI}

                        >

                            {

                                loading
                                    ? "답변 생성 중..."
                                    : "질문하기"

                            }

                        </button>

                    </div>

                </div>

            </div>

        </div>

    );
}

export default AIChat;