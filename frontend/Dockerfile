# ==========================================
# 1단계: React 빌드
# ==========================================
FROM node:22-alpine AS build

# 컨테이너 내부 작업 폴더
WORKDIR /app

# 의존성 파일 먼저 복사
COPY package*.json ./

# package-lock.json 기준으로 의존성 설치
RUN npm ci

# React 프로젝트 전체 복사
COPY . .

# Vite Production Build
# 결과물: /app/dist
RUN npm run build


# ==========================================
# 2단계: Nginx로 React 실행
# ==========================================
FROM nginx:alpine

# React 기본 Nginx 설정을
# 우리가 작성할 설정으로 교체
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 위 build 단계에서 만들어진 dist를
# Nginx 웹 루트로 복사
COPY --from=build /app/dist /usr/share/nginx/html

# HTTP 포트
EXPOSE 80

# Nginx 실행
CMD ["nginx", "-g", "daemon off;"]