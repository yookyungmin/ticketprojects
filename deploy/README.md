# 🚀 TicketFest Backend CI/CD & AWS 배포 가이드

## 📋 개요

TicketFest Backend 프로젝트를 위한 CI/CD 파이프라인과 AWS 배포 설정입니다. GitHub Actions를 사용하여 자동화된 빌드, 테스트, Docker 검증 및 AWS EC2 배포를 수행합니다.

## 🏗️ 아키텍처

```
GitHub Repository → GitHub Actions → EC2 SSH Deploy
                                    ↓
                           Backend Test / Frontend Build / Docker Validate
```

## 📁 생성된 파일들

### CI/CD 설정
- `../.github/workflows/ci-cd.yml` - 저장소 루트 GitHub Actions 워크플로우
- `Dockerfile` - Docker 이미지 빌드 설정
- `.dockerignore` - Docker 빌드 제외 파일
- `../../frontend/Dockerfile` - 프론트 정적 배포용 Docker 이미지 빌드 설정
- `../../frontend/nginx.conf` - 프론트 Nginx 설정

### 배포 스크립트
- `deploy/deploy-ec2.sh` - EC2 배포 스크립트
- `deploy/deploy-ecs.sh` - ECS 배포 스크립트
- `deploy/bootstrap-ec2.sh` - EC2 초기 서버 준비 스크립트
- `deploy/ecs-task-definition.json` - ECS 태스크 정의

### 설정 파일
- `deploy/application-prod.yml` - Production 환경 설정

## 🔧 사전 준비 사항

### 1. GitHub Secrets 설정

GitHub Repository의 Settings → Secrets and variables → Actions에서 아래 시크릿들을 추가하세요:

보다 간단한 점검표는 저장소 루트의 `GITHUB_SECRETS_CHECKLIST.md`를 참고하세요.

#### EC2 접속 관련
```
EC2_HOST=your_ec2_public_ip_or_dns
EC2_USER=ubuntu
EC2_SSH_KEY=your_private_key_contents
```

#### 애플리케이션 환경 변수
```
DB_HOST=your_rds_endpoint
DB_PORT=3306
DB_NAME=ticketfest
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
JWT_SECRET=your_jwt_secret_key_at_least_256_bits_long
```

### 2. EC2 서버 사전 준비

```bash
chmod +x backend/deploy/bootstrap-ec2.sh
backend/deploy/bootstrap-ec2.sh
```

## 🚀 배포 방법

### 1. GitHub Actions 자동 배포

main 브랜치에 코드를 푸시하면 자동으로 배포가 진행됩니다:

```bash
git add .
git commit -m "feat: add CI/CD configuration"
git push origin main
```

### 2. 수동 EC2 배포

EC2 서버에서 직접 배포 스크립트 실행:

```bash
# 배포 스크립트 다운로드 및 실행
chmod +x deploy-ec2.sh
./deploy-ec2.sh
```

### 3. 수동 ECS 배포

```bash
# ECS 배포 스크립트 실행
chmod +x deploy-ecs.sh
./deploy-ecs.sh
```

## 🔄 CI/CD 파이프라인 단계

### 1. Test (테스트)
- 코드 체크아웃
- JDK 17 설정
- Gradle 캐싱
- 단위 테스트 실행
- 애플리케이션 빌드

### 2. Frontend Build
- Node 20 설정
- `npm ci`
- `npm run build`

### 3. Docker Validate
- `docker compose config` 검증
- 백엔드 Docker 이미지 빌드 검증
- 프론트 Docker 이미지 빌드 검증

### 4. Deploy (배포)
- EC2에 백엔드/프론트 compose 스택 업로드
- `.env` 파일 생성
- `mysql + app + frontend + nginx` 서비스 재기동

### 5. Health Check (상태 확인)
- 애플리케이션 시작 대기
- `/api/performances` 엔드포인트 호출
- 배포 성공/실패 확인

## 🐳 Docker 이미지

### 빌드
```bash
# 로컬에서 Docker 이미지 빌드
docker build -t ticketfest-backend .
docker build -t ticketfest-frontend ../frontend

# Compose 구성 검증
docker compose -f docker-compose.yml config
docker compose --profile production -f docker-compose.yml config
```

## 📊 모니터링

### 헬스 체크
```bash
# 애플리케이션 상태 확인
curl http://localhost:8282/api/performances
```

### 로그 확인
```bash
# Docker 컨테이너 로그
docker logs ticketfest-backend

# 실시간 로그
docker logs -f ticketfest-backend
```

## 🔒 보안 설정

### 1. 데이터베이스 보안
- RDS 보안 그룹 설정
- SSL 연결 강제
- 최소 권한 원칙 적용

### 2. 네트워크 보안
- VPC 내부에서 통신
- 로드 밸런서 보안 그룹 설정
- HTTPS 적용 (Let's Encrypt)

### 3. 애플리케이션 보안
- JWT 토큰 만료 시간 설정
- CORS 정책 설정
- 보안 헤더 추가

## 🛠️ 문제 해결

### 일반적인 문제들

#### 1. Docker 빌드 실패
```bash
# Gradle 캐시 정리
./gradlew clean

# Docker 이미지 강제 재빌드
docker build --no-cache -t ticketfest-backend .
```

#### 2. 데이터베이스 연결 실패
```bash
# RDS 보안 그룹 확인
aws ec2 describe-security-groups --group-ids sg-xxxxx

# 데이터베이스 연결 테스트
mysql -h your-rds-endpoint -u username -p
```

#### 3. 헬스 체크 실패
```bash
# 애플리케이션 로그 확인
docker logs ticketfest-backend

# 포트 확인
netstat -tlnp | grep 8282
```

## 📝 추가 설정

### 1. SSL/TLS 설정
```bash
# Let's Encrypt 인증서 설치
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d yourdomain.com
```

### 2. 도메인 설정
- Route 53에서 도메인 구매
- A 레코드에 로드 밸런서 IP 연결
- SSL 인증서 적용

### 3. 백업 설정
```bash
# 데이터베이스 자동 백업
aws rds modify-db-instance \
  --db-instance-identifier ticketfest-db \
  --backup-retention-period 7 \
  --preferred-backup-window "03:00-04:00"
```

## 🎯 최적화 팁

### 1. 성능 최적화
- HikariCP 커넥션 풀 튜닝
- JVM 메모리 설정 최적화
- 데이터베이스 인덱스 추가

### 2. 비용 최적화
- EC2 인스턴스 타입 조정
- EBS 볼륨 최적화
- Auto Scaling 설정

### 3. 모니터링 강화
- CloudWatch 알람 설정
- 애플리케이션 메트릭 수집
- 에러 로그 분석

---

## 📞 지원

배포 중 문제가 발생하면 아래를 확인하세요:
1. GitHub Actions 로그 확인
2. AWS CloudWatch 로그 확인
3. Docker 컨테이너 상태 확인
4. 보안 그룹 및 네트워크 설정 확인

성공적인 배포를 기원합니다! 🎉
