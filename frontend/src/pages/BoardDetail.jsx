import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import api from "../api/axios";

import "../styles/common.css";
import "../styles/boardDetail.css";

/**
 * 게시글 상세 조회 페이지
 *
 * 역할
 * 1. 게시글 상세 조회
 * 2. 게시글 삭제
 * 3. 수정 페이지 이동
 * 4. 목록 페이지 이동
 */
function BoardDetail() {

    // URL의 게시글 번호
    const { id } = useParams();

    // 페이지 이동
    const navigate = useNavigate();

    // 게시글
    const [post, setPost] = useState(null);

    /**
     * 게시글 조회
     */
    const loadPost = async () => {

        try {

            const response = await api.get(`/api/posts/${id}`);

            setPost(response.data);

        } catch (error) {

            console.error(error);

            alert("게시글을 불러올 수 없습니다.");

            navigate("/board");

        }

    };

    /**
     * 게시글 삭제
     */
    const deletePost = async () => {

        const check = window.confirm("게시글을 삭제하시겠습니까?");

        if (!check) {

            return;

        }

        try {

            await api.delete(`/api/posts/${id}`);

            alert("게시글이 삭제되었습니다.");

            navigate("/board");

        } catch (error) {

            console.error(error);

            alert("게시글 삭제에 실패했습니다.");

        }

    };

    useEffect(() => {

        loadPost();

    }, []);

    if (!post) {

        return <h2>Loading...</h2>;

    }

    return (

        <div className="container">

            <h2 className="page-title">
                게시글 상세
            </h2>

            <hr className="detail-divider" />

            <h3 className="detail-title">
                {post.title}
            </h3>

            <div className="detail-info">

                <span>
                    <b>작성자</b> {post.writer}
                </span>

                <span>
                    <b>조회수</b> {post.viewCount}
                </span>

                <span>
                    <b>작성일</b>{" "}
                    {new Date(post.createdAt).toLocaleString()}
                </span>

                <span>
                    <b>수정일</b>{" "}
                    {new Date(post.updatedAt).toLocaleString()}
                </span>

            </div>

            <hr className="detail-divider" />

            <div className="detail-content">

                {post.content}

            </div>

            <div className="detail-button-group">

                <button

                    className="btn"

                    onClick={() =>
                        navigate(`/board/edit/${id}`)
                    }

                >
                    수정
                </button>

                <button

                    className="btn btn-danger"

                    onClick={deletePost}

                >
                    삭제
                </button>

                <button

                    className="btn btn-gray"

                    onClick={() =>
                        navigate("/board")
                    }

                >
                    목록
                </button>

            </div>

        </div>

    );

}

export default BoardDetail;