import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

import "../styles/common.css";
import "../styles/login.css";

/**
 * 로그인 페이지
 *
 * 역할
 * 1. 이메일 입력
 * 2. 비밀번호 입력
 * 3. 로그인 요청
 * 4. JWT 저장
 * 5. 로그인 성공 시 회원 페이지 이동
 */
function Login() {

    // 이메일
    const [email, setEmail] = useState("");

    // 비밀번호
    const [password, setPassword] = useState("");

    // 페이지 이동
    const navigate = useNavigate();

    /**
     * 로그인
     *
     * POST /api/auth/login
     */
    const login = async () => {

        // 이메일 입력 여부 확인
        if (!email.trim()) {

            alert("이메일을 입력하세요.");

            return;

        }

        // 비밀번호 입력 여부 확인
        if (!password.trim()) {

            alert("비밀번호를 입력하세요.");

            return;

        }

        try {

            // 로그인 요청
            const response = await api.post(
                "/api/auth/login",
                {
                    email,
                    password
                }
            );

            // JWT 저장
            const token = response.data.token;

            localStorage.setItem("token", token);

            alert("로그인 성공");

            // 회원 페이지 이동
            navigate("/member");

        } catch (error) {

            console.error(error);

            alert("로그인 실패");

        }

    };

    return (

        <div className="login-box">

            {/* 페이지 제목 */}
            <h2 className="login-title">
                로그인
            </h2>

            {/* 로그인 입력 영역 */}
            <div className="login-form">

                {/* 이메일 */}
                <input

                    className="input"

                    type="email"

                    placeholder="이메일"

                    value={email}

                    onChange={(e) =>
                        setEmail(e.target.value)
                    }

                />

                {/* 비밀번호 */}
                <input

                    className="input"

                    type="password"

                    placeholder="비밀번호"

                    value={password}

                    onChange={(e) =>
                        setPassword(e.target.value)
                    }

                    // Enter 입력 시 로그인
                    onKeyDown={(e) => {

                        if (e.key === "Enter") {

                            login();

                        }

                    }}

                />

                {/* 버튼 영역 */}
                <div className="login-button-group">

                    {/* 로그인 */}
                    <button

                        className="btn"

                        onClick={login}

                    >
                        로그인
                    </button>

                    {/* 회원가입 페이지 이동 */}
                    <button

                        className="btn btn-gray"

                        onClick={() =>
                            navigate("/signup")
                        }

                    >
                        회원가입
                    </button>

                </div>

            </div>

        </div>

    );

}

export default Login;