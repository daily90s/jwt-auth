import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

import "../styles/common.css";
import "../styles/boardWrite.css";

/**
 * 게시글 작성 페이지
 *
 * 역할
 * 1. 제목 입력
 * 2. 내용 입력
 * 3. 게시글 등록
 * 4. 등록 성공 시 게시글 목록으로 이동
 */
function BoardWrite() {

    // 페이지 이동
    const navigate = useNavigate();

    // 제목
    const [title, setTitle] = useState("");

    // 내용
    const [content, setContent] = useState("");

    /**
     * 게시글 등록
     */
    const writePost = async () => {

        if (!title.trim()) {

            alert("제목을 입력하세요.");

            return;

        }

        if (!content.trim()) {

            alert("내용을 입력하세요.");

            return;

        }

        try {

            await api.post("/api/posts", {

                title,
                content

            });

            alert("게시글이 등록되었습니다.");

            navigate("/board");

        } catch (error) {

            console.error(error);

            alert("게시글 등록에 실패했습니다.");

        }

    };

    return (

        <div className="container">

            {/* 페이지 제목 */}
            <h2 className="page-title">
                게시글 작성
            </h2>

            <div className="write-form">

                {/* 제목 */}
                <input

                    className="input write-title"

                    type="text"

                    placeholder="제목"

                    value={title}

                    onChange={(e) =>
                        setTitle(e.target.value)
                    }

                />

                {/* 내용 */}
                <textarea

                    className="write-content"

                    placeholder="내용을 입력하세요."

                    value={content}

                    onChange={(e) =>
                        setContent(e.target.value)
                    }

                />

                {/* 버튼 */}
                <div className="write-button-group">

                    <button

                        className="btn"

                        onClick={writePost}

                    >
                        등록
                    </button>

                    <button

                        className="btn btn-gray"

                        onClick={() =>
                            navigate("/board")
                        }

                    >
                        취소
                    </button>

                </div>

            </div>

        </div>

    );

}

export default BoardWrite;