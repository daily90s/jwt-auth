import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import api from "../api/axios";

import "../styles/common.css";
import "../styles/boardWrite.css";

function BoardEdit() {

    const { id } = useParams();

    const navigate = useNavigate();

    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");

    /**
     * 게시글 조회
     */
    const loadPost = async () => {

        try {

            const response = await api.get(`/api/posts/${id}`);

            setTitle(response.data.title);
            setContent(response.data.content);

        } catch (error) {

            console.error(error);

            alert("게시글을 불러올 수 없습니다.");

            navigate("/board");

        }

    };

    /**
     * 게시글 수정
     */
    const updatePost = async () => {

        if (!title.trim()) {

            alert("제목을 입력하세요.");

            return;

        }

        if (!content.trim()) {

            alert("내용을 입력하세요.");

            return;

        }

        try {

            await api.put(`/api/posts/${id}`, {

                title,
                content

            });

            alert("게시글이 수정되었습니다.");

            navigate(`/board/${id}`);

        } catch (error) {

            console.error(error);

            alert("게시글 수정에 실패했습니다.");

        }

    };

    useEffect(() => {

        loadPost();

    }, []);

    return (

        <div className="container">

            <h2 className="page-title">
                게시글 수정
            </h2>

            <div className="write-form">

                {/* 제목 */}

                <input

                    className="input write-title"

                    type="text"

                    value={title}

                    onChange={(e) =>
                        setTitle(e.target.value)
                    }

                />

                {/* 내용 */}

                <textarea

                    className="write-content"

                    value={content}

                    onChange={(e) =>
                        setContent(e.target.value)
                    }

                />

                {/* 버튼 */}

                <div className="write-button-group">

                    <button

                        className="btn"

                        onClick={updatePost}

                    >
                        수정 완료
                    </button>

                    <button

                        className="btn btn-gray"

                        onClick={() =>
                            navigate(`/board/${id}`)
                        }

                    >
                        취소
                    </button>

                </div>

            </div>

        </div>

    );

}

export default BoardEdit;