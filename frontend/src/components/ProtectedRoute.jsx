import { Navigate, Outlet } from "react-router-dom";

/**
 * 로그인 여부를 확인하는 컴포넌트
 *
 * 역할
 * 1. localStorage에서 JWT 토큰 확인
 * 2. 토큰이 없으면 로그인 페이지로 이동
 * 3. 토큰이 있으면 다음(Route)으로 이동
 *
 * 다음 Route는 <Outlet /> 위치에 출력된다.
 */
function ProtectedRoute() {

    // 브라우저에 저장된 JWT 토큰
    const token = localStorage.getItem("token");

    // 토큰이 없으면 로그인 페이지로 이동
    if (!token) {
        return <Navigate to="/login" replace />;
    }

    // 인증 성공
    // 다음 Route(Layout)를 실행한다.
    return <Outlet />;

}

export default ProtectedRoute;