import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/axios";

import "../styles/common.css";
import "../styles/boardList.css";

/**
 * 게시글 목록 페이지
 *
 * 역할
 * 1. 게시글 목록 조회
 * 2. 제목 검색
 * 3. 페이지 이동
 * 4. 페이지당 게시글 개수 변경
 * 5. 게시글 상세 이동
 * 6. 글쓰기 페이지 이동
 */
function BoardList() {

    // 페이지 이동
    const navigate = useNavigate();

    // 게시글 목록
    const [posts, setPosts] = useState([]);

    // 현재 페이지
    const [page, setPage] = useState(0);

    // 페이지당 게시글 개수
    const [size, setSize] = useState(10);

    // 전체 페이지 수
    const [totalPages, setTotalPages] = useState(0);

    // 검색어
    const [keyword, setKeyword] = useState("");

    /**
     * 게시글 목록 조회
     */
    const loadPosts = async () => {

        try {

            const response = await api.get("/api/posts", {

                params: {
                    page,
                    size,
                    keyword
                }

            });

            setPosts(response.data.content);

            setTotalPages(response.data.totalPages);

        } catch (error) {

            console.error(error);

            alert("게시글을 불러오지 못했습니다.");

        }

    };

    /**
     * 게시글 검색
     */
    const searchPosts = () => {

        if (page !== 0) {

            setPage(0);

            return;

        }

        loadPosts();

    };

    /**
     * 이전 페이지
     */
    const prevPage = () => {

        if (page > 0) {

            setPage(page - 1);

        }

    };

    /**
     * 다음 페이지
     */
    const nextPage = () => {

        if (page < totalPages - 1) {

            setPage(page + 1);

        }

    };

    /**
     * page 또는 size가 변경되면 다시 조회
     */
    useEffect(() => {

        loadPosts();

    }, [page, size]);

    return (

        <div className="container">

            <h2 className="page-title">
                게시판
            </h2>

            {/* 검색 */}
            <div className="board-search">

                <input

                    className="input"

                    type="text"

                    placeholder="제목 검색"

                    value={keyword}

                    onChange={(e) =>
                        setKeyword(e.target.value)
                    }

                    onKeyDown={(e) => {

                        if (e.key === "Enter") {

                            searchPosts();

                        }

                    }}

                />

                <button

                    className="btn"

                    onClick={searchPosts}

                >
                    검색
                </button>

            </div>

            {/* 게시글 개수 */}
            <div className="board-option">

                <label>
                    게시글 개수
                </label>

                <select

                    className="select"

                    value={size}

                    onChange={(e) => {

                        setPage(0);

                        setSize(Number(e.target.value));

                    }}

                >

                    <option value={10}>10개</option>

                    <option value={20}>20개</option>

                    <option value={30}>30개</option>

                    <option value={50}>50개</option>

                </select>

            </div>

            {/* 글쓰기 */}
            <button

                className="btn"

                onClick={() => navigate("/board/write")}

            >
                글쓰기
            </button>

            {/* 게시글 목록 */}
            <table className="board-table">

                <thead>

                <tr>

                    <th>번호</th>

                    <th>제목</th>

                    <th>작성자</th>

                    <th>조회수</th>

                    <th>작성일</th>

                </tr>

                </thead>

                <tbody>

                {posts.map((post) => (

                    <tr

                        key={post.id}

                        onClick={() =>
                            navigate(`/board/${post.id}`)
                        }

                    >

                        <td>{post.id}</td>

                        <td>{post.title}</td>

                        <td>{post.writer}</td>

                        <td>{post.viewCount}</td>

                        <td>
                            {new Date(post.createdAt).toLocaleString()}
                        </td>

                    </tr>

                ))}

                </tbody>

            </table>

            {/* 페이지 번호 */}
            <div className="pagination">

                {page > 0 && (

                    <button
                        onClick={prevPage}
                        className="page-btn"
                    >
                        이전
                    </button>

                )}

                {[...Array(totalPages)].map((_, index) => (

                    <button

                        key={index}

                        className="page-btn"

                        onClick={() => setPage(index)}

                        disabled={page === index}

                    >

                        {index + 1}

                    </button>

                ))}

                {page < totalPages - 1 && (

                    <button
                        onClick={nextPage}
                        className="page-btn"
                    >
                        다음
                    </button>

                )}

            </div>

        </div>

    );

}

export default BoardList;