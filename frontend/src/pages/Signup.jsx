import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

import "../styles/common.css";
import "../styles/login.css";

/**
 * 회원가입 페이지
 *
 * 역할
 * 1. 이름 입력
 * 2. 이메일 입력
 * 3. 비밀번호 입력
 * 4. 회원가입 요청
 * 5. 회원가입 성공 시 로그인 페이지 이동
 */
function Signup() {

    // 이름
    const [name, setName] = useState("");

    // 이메일
    const [email, setEmail] = useState("");

    // 비밀번호
    const [password, setPassword] = useState("");

    // 페이지 이동
    const navigate = useNavigate();

    /**
     * 회원가입
     *
     * POST /api/auth/signup
     */
    const signup = async () => {

        // 이름 입력 여부 확인
        if (!name.trim()) {

            alert("이름을 입력하세요.");

            return;

        }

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

            // 회원가입 요청
            await api.post("/api/auth/signup", {

                name,
                email,
                password

            });

            alert("회원가입이 완료되었습니다.");

            // 로그인 페이지 이동
            navigate("/login");

        } catch (error) {

            console.error(error);

            alert("회원가입에 실패했습니다.");

        }

    };

    return (

        <div className="login-box">

            {/* 페이지 제목 */}
            <h2 className="login-title">
                회원가입
            </h2>

            {/* 회원가입 입력 영역 */}
            <div className="login-form">

                {/* 이름 */}
                <input

                    className="input"

                    type="text"

                    placeholder="이름"

                    value={name}

                    onChange={(e) =>
                        setName(e.target.value)
                    }

                />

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

                    // Enter 입력 시 회원가입
                    onKeyDown={(e) => {

                        if (e.key === "Enter") {

                            signup();

                        }

                    }}

                />

                {/* 버튼 영역 */}
                <div className="login-button-group">

                    {/* 회원가입 */}
                    <button

                        className="btn"

                        onClick={signup}

                    >
                        회원가입
                    </button>

                    {/* 로그인 페이지 이동 */}
                    <button

                        className="btn btn-gray"

                        onClick={() =>
                            navigate("/login")
                        }

                    >
                        로그인
                    </button>

                </div>

            </div>

        </div>

    );

}

export default Signup;