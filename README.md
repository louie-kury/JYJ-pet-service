# louie-kury-pet-service

루이쿠리 반려동물 서비스입니다. 반려동물 등록·목록·상세 조회·수정·삭제에는 인증이 필요합니다.

## 개발 환경

| 항목 | 버전 / 기준 |
| --- | --- |
| Java / JDK | 17 |
| Spring Boot | 4.1.2 |
| Gradle | Wrapper 8.14.3 (`./gradlew`) |
| MySQL | 8.4.13 |
| MongoDB | Atlas 8.0.39, 개발 클러스터 `louie-kury-dev` |
| MongoDB 마이그레이션 | Liquibase core·MongoDB 확장 5.0.4, 별도 MongoDB 드라이버 5.9.1 |
| 업무·API·로그 시간대 | `Asia/Seoul` / UTC+09:00 |

종·품종·접종명 기준 데이터는 MySQL, 반려동물 본체와 나머지 이 서비스의 데이터는 MongoDB에 저장합니다. MongoDB 개발 DB 이름은 `louie_kury_pet_dev`이며 등록 기본정보는 `pets` 컬렉션에 저장합니다. 종·품종은 MySQL UUID로 참조합니다. 과거 `dog`·`cat` 및 품종 ID의 이관은 [이관 결정 문서](docs/adr/0004-species-breed-mysql.md)를 참고합니다. DB 이름 설정만으로 마이그레이션 이력·필수 인덱스가 준비되지는 않습니다.

등록·목록·상세·수정·삭제 및 예방접종 API는 Gateway의 내부 인증을 사용합니다. 외부 클라이언트는 Gateway에 `Authorization: Bearer <accessToken>`을 전달합니다. Gateway가 검증 후 전달하는 `X-Account-Id`와 `X-Internal-Token`을 Pet이 검증하며, 내부 헤더는 외부 클라이언트가 직접 지정하지 않습니다. Gateway를 거치지 않는 기존 Bearer 직접 호출은 사용할 수 없습니다. 등록은 인증된 회원 ID를 소유자로 저장하고 본인의 미삭제 동물만 반환합니다.

`PET_AUTH_INTERNAL_TOKEN_SECRET`에 Gateway의 `GATEWAY_INTERNAL_TOKEN_SECRET`과 같은 전용 비밀값을 안전하게 주입합니다. 값은 최소 32 UTF-8 바이트이며 Base64 디코딩이나 공백 제거 없이 그대로 사용합니다. 설정이 없거나 짧으면 보호 요청은 503으로 차단됩니다. 저장소·로그에 비밀값을 남기지 마세요. 테스트 및 로컬 개발도 Gateway를 통해 호출하고, 별도로 안전한 테스트 키와 테스트용 Gateway를 사용합니다. Pet 포트는 Gateway 등 허용된 서비스만 접근하도록 네트워크에서 제한해야 하며 실제 제한 여부를 배포 환경에서 확인해야 합니다. 키 변경 시 Gateway와 Pet이 같은 키를 사용하도록 배포 순서와 중단 시간을 조율합니다. 서비스 간 연결 및 직접 접근 제한은 실제 환경에서 별도로 검증해야 합니다.

개발 서버 배포는 `dev`에 푸시한 빌드·테스트와 이미지 게시가 성공하면 자동으로 실행됩니다. 수동 실행은 `dev` 또는 `develop`에서 가능합니다. Windows 실행기의 `DEV_COMPOSE_DIR`에 있는 `docker-compose.yml`의 `pet-service` 이미지를 받아 갱신하므로, 해당 이미지가 CI에서 게시하는 `IMAGE_REPOSITORY`의 `latest`와 일치해야 합니다. 배포 담당자는 서버의 Pet 키 주입, Gateway 키와의 일치 및 접근 제한을 확인합니다.

Eureka 클라이언트는 기본적으로 활성화되며 `pet-service`로 등록합니다. 기본 Eureka 주소는 `http://localhost:8761/eureka/`이고, 다른 서버나 Docker Compose에서는 `EUREKA_SERVER_URL`을 접근 가능한 주소로 지정합니다. 인스턴스 주소는 기본적으로 IP를 우선하며, 자동 감지된 IP가 올바르지 않으면 `EUREKA_INSTANCE_IP_ADDRESS=<이 서버에 접근 가능한 IP>`로 지정할 수 있습니다. 호스트 이름을 우선하려면 `EUREKA_PREFER_IP_ADDRESS=false`를 설정합니다. 로컬에서 Eureka 없이 실행할 때는 `EUREKA_CLIENT_ENABLED=false`로 비활성화할 수 있습니다. Gateway의 Swagger 문서 조회에는 `SWAGGER_ENABLED=true`와 `SWAGGER_API_DOCS_PATH=/api/docs`를 함께 지정합니다. 이 설정은 인증 방식을 변경하지 않습니다.

## 실행 준비

JDK 17을 설치하고 `JAVA_HOME`과 `PATH`를 설정합니다. macOS 예시:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
```

로컬 MySQL을 Docker Compose로 준비하려면 Docker Desktop을 실행하고 서비스 루트에서 다음 순서로 진행합니다.

1. `cp -n .env.example .env`로 예시를 복사합니다. 기존 `.env`는 덮어쓰지 않습니다.
2. `.env`의 `MYSQL_ROOT_PASSWORD`와 `MYSQL_PASSWORD`를 각각 로컬 개발용 비밀번호로 바꿉니다.
3. 아래 명령으로 MySQL 8.4.13을 실행하고 상태와 로그를 확인합니다. 로그에 접속 준비가 완료된 뒤 애플리케이션을 실행합니다.

```sh
docker compose up -d
docker compose ps
docker compose logs --tail=50 mysql
```

MySQL은 `127.0.0.1:3306`, DB는 `louie_kury_pet_dev`, 서비스 사용자는 `pet_service`입니다. 같은 포트나 `louie-kury-mysql` 이름을 쓰는 기존 컨테이너가 있으면 용도를 확인하고 조정하며 임의로 삭제하지 않습니다. 데이터는 `louie-kury-mysql-data` 볼륨에 남습니다. 초기화된 볼륨에서는 `.env`의 비밀번호를 바꾸는 것만으로 기존 DB 사용자 비밀번호가 변경되지 않습니다.

DB를 준비한 뒤 아래 환경변수를 현재 셸이나 IDE 실행 설정에 지정합니다. 실제 비밀번호·URI를 저장소에 저장하지 마세요. 아래 값은 형식을 설명하는 템플릿이며 그대로 접속할 수 없습니다.

| 환경변수 | 필수 | 설명 |
| --- | --- | --- |
| `MYSQL_URL` | 예 | `jdbc:mysql://<host>:3306/<database>` 형식 |
| `MYSQL_USERNAME` | 예 | MySQL 사용자 |
| `MYSQL_PASSWORD` | 예 | MySQL 비밀번호 |
| `MONGODB_URI` | 예 | Atlas에서 발급한 `mongodb+srv://<user>:<password>@<host>/?retryWrites=true&w=majority` 형식의 연결 URI |
| `MONGODB_DATABASE` | 아니요 | 기본값 `louie_kury_pet_dev` |
| `PET_AUTH_INTERNAL_TOKEN_SECRET` | 예 | Gateway와 동일한 내부 토큰 서명 키; 최소 32 UTF-8 바이트 |

Atlas DB 사용자의 접근 권한과 네트워크 접근 설정을 준비해야 합니다. URI의 사용자명·비밀번호에 예약 문자가 있으면 URI 규칙에 맞게 인코딩합니다. Docker Compose는 `.env`를 자동으로 읽지만 호스트에서 실행하는 Spring Boot·IDE에는 전달하지 않습니다. `.env.example`의 MySQL 연결값과 `.env`에 설정한 서비스 비밀번호, 별도로 준비한 MongoDB URI를 애플리케이션 실행 환경변수에 지정합니다.

앱 기동 전 MongoDB 마이그레이션을 먼저 실행합니다. 마이그레이션 명령에는 아래 전용 설정만 필요하며 MySQL 연결은 요구하지 않습니다. 실제 URI는 보안된 셸/실행 환경에 지정하고 `.env`를 자동으로 읽는다고 가정하지 않습니다.

| 마이그레이션 환경변수 | 필수 | 설명 |
| --- | --- | --- |
| `MONGODB_MIGRATION_URI` | 예 | 마이그레이션 계정 URI. URI에 DB가 있으면 아래 이름과 일치해야 합니다. |
| `MONGODB_MIGRATION_DATABASE` | 예 | 대상 DB 명시. 개발 예시는 `louie_kury_pet_dev`입니다. |

```sh
./gradlew mongoMigrationStatus
./gradlew mongoMigrate
./gradlew mongoMigrationStatus
./gradlew bootRun
```

`mongoMigrate`의 `MIGRATION_COMPLETE`를 확인한 뒤 앱을 기동합니다. status는 체크섬을 검증하고 미적용 변경 수·ID를 출력하며 앱 실행 준비 상태 전체를 대신 검사하지는 않습니다. 마이그레이션 전용 계정에는 대상 DB의 이력/락 읽기쓰기, 기준 데이터 읽기/추가 및 인덱스 생성 권한이 필요합니다. 앱 계정은 업무 권한 외에 이력/락·구조 읽기 권한이 필요하며 앱이 직접 DDL을 실행하지 않습니다.

Atlas 무료 클러스터 호환을 위해 Liquibase의 이력·락 컬렉션 자동 조정과 validator 설치를 수행하지 않습니다. 이력의 중복 방지 인덱스는 별도로 준비합니다. Liquibase 버전을 올릴 때는 이력·락 컬렉션의 호환성을 검토해야 합니다.

앱 실행에는 앞서 안내한 MySQL·MongoDB 설정이 모두 필요합니다. Hibernate `ddl-auto=none`과 MongoDB 자동 인덱스 생성 비활성화를 유지합니다. 서버는 시작 시 완료 이력·활성 락 부재·등록 키 인덱스를 읽기 전용으로 검사하고 미준비·조회 실패면 기동을 중단합니다. 현재 앱 기동은 과거 MongoDB 종 seed·활성 상태에 의존하지 않습니다. 종·품종 요청은 별도로 MySQL `species`와 `breed` 테이블에 의존합니다. 체크섬의 실제 재계산·변조 거부는 별도 migration/status 명령의 책임이므로 배포 시 해당 검증을 생략하지 않습니다.

## 반려동물 프로필 사진

사진을 포함한 POST 등록에는 `Idempotency-Key`를 보냅니다. 결과가 불명확하면 같은 입력과 키로 재시도합니다. PATCH에서 `profileMediaId` 생략은 유지, 새 ID는 교체, `null`은 제거입니다. Pet은 연결 검증 뒤 기존 MongoDB 문서의 사진 참조를 갱신합니다.

Media 직접 호출 주소는 `PET_MEDIA_BASE_URL`로 설정하며 기본값은 `http://media-service:8082`입니다. Pet과 Media 양쪽에 `PET_MEDIA_JWT_SECRET`을 주입합니다. 이 키는 Gateway→Pet 인증에 사용하는 키와 별도이며 최소 32 UTF-8 바이트입니다. Media는 내부 GET으로 소유자·미삭제·현재 사진 ID를 확인합니다. 허용은 204, 부재나 불일치는 404입니다.

## 빌드와 테스트

```sh
./gradlew clean build
```

테스트만 실행하려면 `./gradlew test`를 사용합니다. 결과는 `build/reports/tests/test/index.html`에서 확인합니다. 빌드와 테스트도 위의 JDK 17 환경에서 실행합니다.

실제 MongoDB 통합 검사를 포함하려면 `PET_TEST_MONGODB_URI`를 테스트 전용 MongoDB URI로 지정한 뒤 `./gradlew test build`를 실행합니다. 설정하지 않으면 MongoDB 통합 검사는 건너뜁니다. 테스트는 전용 DB를 생성·정리하므로 개발·운영 데이터 계정을 그대로 사용하지 않습니다. Mock·웹 검사의 통과와 실제 MongoDB·실행 서버 검증은 구분합니다.
