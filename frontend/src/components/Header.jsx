import { Link, useNavigate } from "react-router-dom";

import "../styles/header.css";

/**
 * 공통 Header
 *
 * 역할
 * 1. 사이트 로고
 * 2. 로그인 여부에 따라 메뉴 변경
 * 3. 로그아웃
 */
function Header() {

    // 페이지 이동
    const navigate = useNavigate();

    // 로그인 여부(JWT 존재 여부)
    const isLogin = !!localStorage.getItem("token");

    /**
     * 로그아웃
     */
    const logout = () => {

        // JWT 삭제
        localStorage.removeItem("token");

        alert("로그아웃 되었습니다.");

        // 로그인 페이지 이동
        navigate("/login");

    };

    return (

        <header className="header">

            {/* ==========================
                로고
            ========================== */}
            <div className="header-logo">

                <Link to="/board">

                    JWT Board

                </Link>

            </div>

            {/* ==========================
                메뉴
            ========================== */}
            <nav className="header-menu">

                {

                    isLogin ? (

                        <>

                            {/* 게시판 */}
                            <Link to="/board">

                                게시판

                            </Link>

                            {/* AI 채팅 */}
                            <Link to="/chat">

                                AI 채팅

                            </Link>

                            {/* 날씨 */}
                            <Link to="/weather">

                                날씨

                            </Link>

                            {/* 내 정보 */}
                            <Link to="/member">

                                내정보

                            </Link>

                            {/* 로그아웃 */}
                            <button

                                className="logout-btn"

                                onClick={logout}

                            >

                                로그아웃

                            </button>

                        </>

                    ) : (

                        <>

                            {/* 로그인 */}
                            <Link to="/login">

                                로그인

                            </Link>

                            {/* 회원가입 */}
                            <Link to="/signup">

                                회원가입

                            </Link>

                        </>

                    )

                }

            </nav>

        </header>

    );

}

export default Header;