# pet-service 배포 가이드

반려동물 정보를 다룹니다. MySQL 과 MongoDB 주소를 환경으로 받습니다.

공통 절차는 [서비스별 배포 가이드](https://github.com/louie-kury/louie-kury-document/blob/dev/docs/deploy/서비스별-배포-가이드.md)에 있습니다.

## 이 서비스

| 항목 | 값 |
| --- | --- |
| 저장소 | `JYJ-pet-service` |
| Compose 서비스 이름 | `pet-service` |
| 컨테이너 이름 | `pet-service` |
| 이미지 | `DOCKER_USERNAME/pet` 또는 변수 `IMAGE_REPOSITORY` |
| 포트 | 호스트 포트 없음 |
| 개발 배포 | `dev` 브랜치 push, Environment `dev` |
| 운영 배포 | `main` 브랜치 push, Environment `prod` |

## 설정을 바꾸는 방법

`deploy/service.yml` 에 컨테이너로 넣을 키를 적습니다. 값 자리는 `${변수이름}` 입니다. 배포할 때 GitHub Actions Environment `dev` 또는 `prod` 의 같은 이름 변수나 secret 이 그 자리에 들어갑니다. 비밀번호는 secret 으로 둡니다.

로컬 테스트는 저장소 루트의 `.env` 를 사용합니다. `.env.example` 을 `.env` 로 복사한 뒤 값을 채우고, 저장소 루트에서 다음을 실행합니다.

```bash
docker compose --env-file .env -f deploy/service.yml up
```

`.env` 는 커밋하지 않습니다. yml 에 `:-기본값` 이 있는 키는 `.env` 와 Actions 변수가 모두 없으면 그 기본값을 씁니다. `:?` 인 키는 값이 없으면 배포가 멈춥니다.

운영 환경의 일반 변수는 `SPRING_PROFILES_ACTIVE`, `MYSQL_URL`, `MYSQL_USERNAME`, `MONGODB_DATABASE`, `EUREKA_SERVER_URL`, `EUREKA_INSTANCE_PREFER_IP_ADDRESS`, `EUREKA_INSTANCE_HOSTNAME`, `SWAGGER_ENABLED`, `SWAGGER_API_DOCS_PATH`입니다. `MYSQL_URL`에는 데이터베이스 이름을 포함한 JDBC 주소를 넣습니다. `MYSQL_PASSWORD`, `MONGODB_URI`, `INTERNAL_JWT_SECRET`은 Secret으로 등록합니다.

운영 배포에서 `INTERNAL_JWT_SECRET`이 비어 있으면 `PET_AUTH_INTERNAL_TOKEN_SECRET`을 사용합니다. `EUREKA_INSTANCE_PREFER_IP_ADDRESS`가 비어 있으면 `EUREKA_PREFER_IP_ADDRESS`를 사용합니다. 개발 배포는 기존 이름을 유지합니다. 운영 배포는 파일을 전송하기 전에 `docker compose config --quiet`로 필수 설정을 검사합니다.

배포는 이 저장소의 `deploy/service.yml` 만 사용하고, 네트워크 `pawintalk-network` 에 붙습니다. 프로젝트 이름은 `deploy-service` 입니다. 바꾸려면 변수 `COMPOSE_PROJECT_NAME`, `DOCKER_NETWORK` 를 둡니다.

## 배포 확인

Actions 에서 개발 PC 배포 또는 운영 EC2 배포가 성공했는지 확인합니다. 실패 로그에는 비어 있는 키 이름만 나오고 값은 나오지 않습니다.
