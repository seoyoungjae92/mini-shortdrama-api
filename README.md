# mini-shortdrama-api

숏드라마 앱 백엔드를 작게 만들어 보는 Kotlin 코루틴 + Spring WebFlux 학습 프로젝트.

- Kotlin 2.4, Spring Boot 4.2 (WebFlux), Spring Data R2DBC + H2, JDK 21
- 실행: `./gradlew bootRun` / 테스트: `./gradlew test` (JDK 21 필요)

## 1단계: 작품, 회차 조회

| API | 설명 |
|---|---|
| `GET /series` | 작품 목록 |
| `GET /series/{id}/episodes` | 회차 목록 (회차 번호 순) |
| `GET /series/{id}` + `X-User-Id` 헤더 | 작품 상세: 회차 목록과 내 시청 기록을 동시에 조회 |

### 왜 이렇게 했나

**JPA 대신 R2DBC**
요청부터 DB까지 블로킹 없이 이어 가려고 R2DBC를 골랐다. JPA를 쓰면 JDBC 호출을 `withContext(Dispatchers.IO)`로 감싸야 하고, 이걸 빠뜨리면 이벤트 루프 스레드가 막혀 서버 전체가 느려진다(`BlockingCallTest`로 재현). 대신 연관관계, 지연 로딩, 더티 체킹은 포기했고, FK는 id 값으로 들고 있다.

**상세 화면은 `coroutineScope` + `async`로 동시 조회**
회차 목록과 시청 기록은 서로 의존하지 않아서, 동시에 조회하면 응답 시간이 합이 아니라 둘 중 긴 쪽이 된다. `coroutineScope`를 쓰면 자식 작업이 스코프 밖으로 새지 않고, 하나가 실패하면 형제 작업이 자동으로 취소된다. `CompletableFuture.allOf`에는 이 보장이 없다.

**시청 기록 실패는 빈 목록으로, 회차 목록 실패는 에러로**
시청 기록은 없어도 화면을 그릴 수 있는 부가 정보라서, 이 조회가 실패했다고 상세 화면 전체를 실패시키지 않는다. 실패는 `async` 안에서 잡아 처리한다. 이때 `CancellationException`은 다시 던진다. 취소까지 삼키면 회차 조회가 실패했을 때 시청 기록 조회가 멈추지 않기 때문이고, 같은 이유로 `runCatching`도 쓰지 않았다.

**테스트는 가상 시간으로 병렬 실행을 검증**
`runTest`의 가상 시간을 써서, 각각 300ms 걸리는 조회 두 개의 총 소요 시간이 600이 아니라 300인지 확인한다. 실제로 기다리지 않으니 매번 같은 결과가 나오고 빠르다. 리포지토리는 Kotlin `by` 위임으로 감싸서 메서드 하나만 느리게 하거나 실패하게 바꿨다(Mockito spy를 쓸 자리).

**`(series_id, episode_no)` 유니크 인덱스**
회차 목록 조회 `where series_id = ? order by episode_no`를 이 인덱스 하나로 정렬 없이 처리한다. 같은 회차 번호가 중복으로 들어가는 것도 막는다.
