import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

import "../styles/common.css";
import "../styles/member.css";

/**
 * 회원 정보 페이지
 *
 * 역할
 * 1. 로그인한 회원 정보 조회
 * 2. 이메일 및 권한 출력
 * 3. 로그아웃
 */
function Member() {

    // 회원 정보
    const [member, setMember] = useState(null);

    // 페이지 이동
    const navigate = useNavigate();

    /**
     * 로그아웃
     *
     * 1. JWT 삭제
     * 2. 로그인 페이지 이동
     */
    const logout = () => {

        // JWT 삭제
        localStorage.removeItem("token");

        alert("로그아웃 되었습니다.");

        // 로그인 페이지 이동
        navigate("/login");

    };

    /**
     * 로그인한 회원 정보 조회
     *
     * GET /api/member/me
     */
    const loadMember = async () => {

        try {

            // 회원 정보 조회
            const response = await api.get("/api/member/me");

            // 회원 정보 저장
            setMember(response.data);

        } catch (error) {

            console.error(error);

            alert("회원 정보를 불러오지 못했습니다.");

        }

    };

    /**
     * 페이지가 처음 실행되면
     * 회원 정보를 조회한다.
     */
    useEffect(() => {

        loadMember();

    }, []);

    /**
     * 회원 정보를 아직 불러오지 못한 경우
     */
    if (!member) {

        return <h2>Loading...</h2>;

    }

    return (

        <div className="container member-card">

            {/* 페이지 제목 */}
            <h2 className="page-title">
                내 정보
            </h2>

            {/* 회원 정보 */}
            <div className="member-info">

                {/* 이메일 */}
                <p>

                    <b>이메일 :</b>

                    {" "}

                    {member.email}

                </p>

                {/* 권한 */}
                <p>

                    <b>권한 :</b>

                    {" "}

                    {member.role}

                </p>

            </div>

            {/* 버튼 영역 */}
            <div className="member-button-group">

                {/* 로그아웃 */}
                <button

                    className="btn btn-danger"

                    onClick={logout}

                >
                    로그아웃
                </button>

            </div>

        </div>

    );

}

export default Member;