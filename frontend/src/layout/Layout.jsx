import { Outlet } from "react-router-dom";
import Header from "../components/Header";

/**
 * 공통 레이아웃
 *
 * Header를 출력하고
 * Outlet 위치에 각 페이지를 보여준다.
 */
function Layout() {

    return (

        <>

            <Header />

            <Outlet />

        </>

    );

}

export default Layout;