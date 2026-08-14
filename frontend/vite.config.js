import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";


export default defineConfig({

  /**
   * ==========================================
   * React
   * ==========================================
   */
  plugins: [
    react()
  ],


  /**
   * ==========================================
   * 개발 서버
   * ==========================================
   *
   * npm run dev
   *
   * React:
   * http://localhost:5173
   *
   * Spring Boot:
   * http://localhost:8080
   */
  server: {

    port: 5173,

    /**
     * ======================================
     * Spring Boot API Proxy
     * ======================================
     *
     * 브라우저:
     *
     * http://localhost:5173/api/weather/all
     *
     * ↓ Vite Proxy
     *
     * http://localhost:8080/api/weather/all
     */
    proxy: {

      "/api": {

        target:
            "http://localhost:8080",

        changeOrigin: true
      }
    }
  },


  /**
   * ==========================================
   * Production Build 로컬 테스트
   * ==========================================
   *
   * npm run build
   * npm run preview
   *
   * 로 실행했을 때도
   * /api 요청을 Spring Boot로 전달합니다.
   */
  preview: {

    port: 4173,

    proxy: {

      "/api": {

        target:
            "http://localhost:8080",

        changeOrigin: true
      }
    }
  }
});