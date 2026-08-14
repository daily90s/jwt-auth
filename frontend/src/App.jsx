import { BrowserRouter, Routes, Route } from "react-router-dom";

// 로그인
import Login from "./pages/Login";

// 회원가입
import Signup from "./pages/Signup";

// 회원 페이지
import Member from "./pages/Member";

// 게시글 목록
import BoardList from "./pages/BoardList";

// 게시글 작성
import BoardWrite from "./pages/BoardWrite";

// 게시글 상세
import BoardDetail from "./pages/BoardDetail";

// 게시글 수정
import BoardEdit from "./pages/BoardEdit";

// 로그인 여부 확인
import ProtectedRoute from "./components/ProtectedRoute";

// 공통 레이아웃(Header, Footer)
import Layout from "./layout/Layout";

// AI 채팅
import AIChat from "./pages/AIChat.jsx";

// 날씨 API
import Weather from "./pages/Weather.jsx";

/**
 * 애플리케이션의 라우팅을 담당하는 컴포넌트
 *
 * 역할
 * 1. URL과 페이지 연결
 * 2. 로그인 여부 확인
 * 3. 공통 레이아웃 적용
 */
function App() {

    return (

        // React Router 시작
        <BrowserRouter>

            <Routes>

                {/* ==========================================
                    기본 경로
                    처음 접속하면 로그인 화면으로 이동
                ========================================== */}
                <Route
                    path="/"
                    element={<Login />}
                />

                {/* ==========================================
                    로그인 페이지
                    인증 없이 접근 가능
                ========================================== */}
                <Route
                    path="/login"
                    element={<Login />}
                />

                {/* ==========================================
                    회원가입 페이지
                    인증 없이 접근 가능
                ========================================== */}
                <Route
                    path="/signup"
                    element={<Signup />}
                />

                {/* ==========================================
                    인증이 필요한 페이지
                    ProtectedRoute에서 JWT를 검사한다.
                    인증 성공 시 <Outlet />으로 다음 Route 실행
                ========================================== */}
                <Route element={<ProtectedRoute />}>

                    {/* ==========================================
                        공통 레이아웃
                        Header / Footer를 한 번만 적용
                    ========================================== */}
                    <Route element={<Layout />}>

                        {/* 회원 페이지 */}
                        <Route
                            path="/member"
                            element={<Member />}
                        />

                        {/* 게시글 목록 */}
                        <Route
                            path="/board"
                            element={<BoardList />}
                        />

                        {/* 게시글 작성 */}
                        <Route
                            path="/board/write"
                            element={<BoardWrite />}
                        />

                        {/* 게시글 상세 */}
                        <Route
                            path="/board/:id"
                            element={<BoardDetail />}
                        />

                        {/* 게시글 수정 */}
                        <Route
                            path="/board/edit/:id"
                            element={<BoardEdit />}
                        />

                        {/* AI 채팅 */}
                        <Route
                            path="/chat"
                            element={<AIChat />}
                        />

                        {/*날씨 API*/}
                        <Route
                            path="/weather"
                            element={<Weather />}

                        />

                    </Route>

                </Route>

            </Routes>

        </BrowserRouter>

    );

}

export default App;