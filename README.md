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

종·품종·접종명 기준 데이터는 MySQL, 반려동물 본체와 나머지 이 서비스의 데이터는 MongoDB에 저장합니다. MongoDB 개발 DB 이름은 `louie_kury_pet_dev`이며 등록 기본정보는 `pets` 컬렉션에 저장합니다. 종·품종은 MySQL UUID로 참조합니다. 과거 `dog`·`cat` 및 품종 ID의 이관은 아래 절을 참고합니다. DB 이름 설정만으로 마이그레이션 이력·필수 인덱스가 준비되지는 않습니다.

등록·목록·상세 조회·수정·삭제의 인증에는 `pet.auth.jwks-uri`, `pet.auth.issuer`, `pet.auth.audience` 설정이 필요합니다. 요청에는 `Authorization: Bearer <accessToken>`을 전달합니다. 등록은 인증된 회원 ID를 소유자로 저장하고 목록은 본인의 미삭제 동물만 반환합니다. 삭제는 본인 동물에 삭제 시각을 기록하며 성공 시 204를 반환합니다. 기존 소유자 미연결 데이터는 목록에서 제외되고 삭제할 수 없습니다. 상담 상태 확인 및 미디어 접근 연동은 후속 작업입니다.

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

앱 실행에는 앞서 안내한 MySQL·MongoDB 설정이 모두 필요합니다. Hibernate `ddl-auto=none`과 MongoDB 자동 인덱스 생성 비활성화를 유지합니다. 서버는 시작 시 완료 이력·활성 락 부재·등록 키 인덱스를 읽기 전용으로 검사하고 미준비·조회 실패면 기동을 중단합니다. 현재 앱 기동은 과거 MongoDB 종 seed·활성 상태에 의존하지 않습니다. 종·품종 요청은 별도로 MySQL `species`와 `breed` 테이블에 의존합니다. 체크섬의 실제 재계산·변조 거부는 별도 migration/status 명령의 책임이므로 배포 시 해당 검증을 생략하지 않습니다.

## 빌드와 테스트

```sh
./gradlew clean build
```

테스트만 실행하려면 `./gradlew test`를 사용합니다. 결과는 `build/reports/tests/test/index.html`에서 확인합니다. 빌드와 테스트도 위의 JDK 17 환경에서 실행합니다.

실제 MongoDB 통합 검사를 포함하려면 `PET_TEST_MONGODB_URI`를 테스트 전용 MongoDB URI로 지정한 뒤 `./gradlew test build`를 실행합니다. 설정하지 않으면 MongoDB 통합 검사는 건너뜁니다. 테스트는 전용 DB를 생성·정리하므로 개발·운영 데이터 계정을 그대로 사용하지 않습니다. Mock·웹 검사의 통과와 실제 MongoDB·실행 서버 검증은 구분합니다.

## 종·품종 MySQL 이관

이관 전 `species`·`breed`의 실제 스키마와 기존 데이터를 확인합니다. 빈 DB의 초기 테이블 생성 예시는 `src/migration/resources/db/mysql/catalog-schema.sql`이며 기존 테이블에 무조건 실행하지 않습니다. 이관 도구는 기존 MySQL 값이 이관 UUID·이름과 충돌하거나 MongoDB 참조가 누락되면 중단합니다. 과거 활성 여부는 MySQL에 보존하지 않습니다.

서비스 쓰기를 중단하고 MySQL·MongoDB를 백업합니다. 이관 계정의 `MONGODB_MIGRATION_URI`, `MONGODB_MIGRATION_DATABASE`, `MYSQL_MIGRATION_URL`, `MYSQL_MIGRATION_USERNAME`, `MYSQL_MIGRATION_PASSWORD`를 보안된 실행 환경에 설정합니다. MongoDB 계정에는 `pet_species`·`pets` 읽기 및 `pets` 갱신, MySQL 계정에는 `species`·`breed` 읽기·삽입 권한이 필요합니다.

```sh
./gradlew catalogMigration
./gradlew catalogMigration -PcatalogAction=apply
./gradlew catalogMigration
```

기본 실행은 읽기 전용 사전 확인이며 `CATALOG_PLAN`만 출력합니다. `apply`는 MySQL 기준 데이터를 먼저 커밋하고 MongoDB의 동물·등록 스냅샷 참조를 갱신합니다. 두 DB를 함께 롤백하지 않으므로 중단 시 서비스를 시작하지 말고 원인을 확인한 뒤 동일 명령을 재실행합니다. 완료 후 데이터와 API를 확인한 다음에 서비스를 시작합니다. `dog`·`cat` 등 기존 ID는 UUID로 바뀌므로 클라이언트와 연동 데이터도 함께 전환해야 합니다. MySQL에서 `SELECT uuid, name FROM species`와 `SELECT uuid, species_id, name FROM breed`로 전환된 기준 ID를 확인할 수 있습니다. 현재 서비스에는 종 목록 조회 API가 구현되어 있지 않습니다. 상세 내용은 `docs/adr/0004-species-breed-mysql.md`를 참고합니다.

실제 미디어 서비스 연동은 아직 구현하지 않았습니다.

## 예방접종 이력 등록

### 예방접종 이력 목록

`GET /api/pets/{petId}/vaccinations?page=0&size=4`는 Bearer 인증 후 선택한 본인 동물의 삭제되지 않은 이력을 반환합니다. `page`는 0부터 시작하며 기본값은 0, `size`는 1~100이고 기본값은 4입니다. 접종일 내림차순, 같은 날짜는 이력 ID 오름차순입니다. 응답의 `data.content`를 이어 붙이고 `data.hasNext`가 true일 때 다음 페이지를 요청할 수 있습니다. 총 개수와 페이지 수는 `totalElements`, `totalPages`에 담깁니다. 이력이 없으면 빈 목록을, 타인·없는·삭제된 동물은 404를 반환합니다. 접종명은 등록 당시 저장한 이름입니다.

페이지 이동 중 이력이 추가되거나 삭제되면 항목이 중복되거나 누락될 수 있으므로 목록을 새로고침해 동기화합니다.
MongoDB에서 삭제 이력 제외·정렬·페이지 선택을 수행하고 요청한 페이지만 애플리케이션에 전달합니다. 이력은 동물 문서의 배열이므로 MongoDB 내부에서 전체 배열을 읽고 정렬하는 비용은 남습니다. MongoDB 5.2 이상의 `$sortArray`가 필요합니다.

`POST /api/pets/{petId}/vaccinations`는 auth-service가 발급한 Bearer 토큰을 검증하고, 현재 소유자이며 삭제되지 않은 반려동물에 접종 이력을 등록합니다. 인증되지 않은 요청은 401, 타인·없는·삭제된 동물은 404입니다. 임의 사용자 ID 헤더는 사용하지 않습니다.

요청 예시: `{"vaccineNameId":"<접종명 UUID>","vaccinatedOn":"2026-11-01","nextVaccinationOn":null,"doseNumber":null,"hospitalName":null,"memo":null}`. 접종명 ID와 접종일은 필수이며 다른 필드는 생략하거나 null로 둘 수 있습니다. 날짜는 `YYYY-MM-DD`입니다. 이는 D12 확정 전 임시 입력 기준이며 차수·날짜의 추가 범위는 아직 정하지 않았습니다. 접종명은 MySQL에서 확인하고 등록 당시의 ID와 이름을 MongoDB의 해당 반려동물 문서에 함께 저장합니다. 표시명 보존은 D18 확정 전 임시 방식입니다. 없는 접종명은 404 `VACCINE_NAME_NOT_FOUND`, 접종명 DB 장애는 503 `VACCINE_QUERY_UNAVAILABLE`입니다.

선택 헤더 `Idempotency-Key`는 영문·숫자·`_ . : -`의 1~128자로 지정합니다. 같은 보호자와 동물에 같은 키와 동일한 요청을 재전송하면 처음의 201 응답을 반환하며, 요청 내용이 다르면 409 `IDEMPOTENCY_CONFLICT`입니다. 키 없이 보낸 요청은 각각 별도로 등록됩니다. 재시도 결과는 동물 문서에 보관하며 현재 만료 정책은 없습니다.

성공은 201과 등록 이력을 반환합니다. 이력 조회 API가 아직 없어 Location은 반환하지 않습니다. 이력은 동물 문서에 포함되므로 MongoDB의 문서 크기 제한에 영향을 받으며 추후 이력 규모와 조회·수정 정책에 따라 저장 구조를 재검토해야 합니다. 접종명 변경·삭제와 이력 저장 사이에는 서로 다른 DB에 걸친 원자적 보장이 없습니다.

## Swagger API 문서

기본적으로 API 문서는 비활성화되어 있습니다. 로컬에서 `SWAGGER_ENABLED=true`를 설정하고 서버를 실행한 뒤 `/swagger-ui.html`에서 문서를 볼 수 있습니다. OpenAPI JSON은 `/v3/api-docs`에서 제공합니다. 문서가 활성화된 서버의 접근 범위는 배포 환경에서 별도로 제한하세요.

인증이 필요한 API는 Swagger UI의 **Authorize**에 access token을 입력합니다 (`Bearer` 접두어는 입력하지 않습니다). 접종명 API는 현재 인증 없이 제공됩니다. API 실행에는 서버와 필요한 DB·인증 설정이 준비되어 있어야 합니다.
