# 기능별 패키지와 읽기 코어 분리

2026-12-04, Asia/Seoul. 병합된 `origin/main`의 `6cfe7e4`와 기존 체크아웃의 트리가 동일함을 확인하고 현재 체크아웃에서 `codex/organize-reader-source`를 만들었다. 기존 수정 파일·버전을 보존했다. 사용자 디자인 문서의 소스 링크 8개는 이동한 파일 경로로만 갱신하고 나머지 텍스트는 기존 바이트와 대조했다.

`:app`은 `reader`, `reader.render`, `reader.text`, `library`, `library.cover`, `data`, `settings`, `ui`, `diagnostics` 패키지를 사용한다. `MainActivity`와 `ReaderApplication`은 기본 패키지에 둔다. 두 격리 서비스의 매니페스트 클래스 이름을 새 패키지에 맞췄다. 테스트 러너와 픽스처 제공자 이름, Gradle·SDK 버전, 앱 설치 ID, 저장 파일명과 형식은 같다.

`:reader-core`는 독립 Kotlin/JVM 모듈이다. 페이지 배치·크롭·줌·가시 타일, 배경 계산, 렌더링 페이지 수명 관리와 관련 단위 검사 27개를 함께 옮겼다. CI가 두 모듈의 테스트를 모두 실행하도록 수정했다. 공용 라이브러리는 기존 Kotlin 표준 라이브러리와 JUnit을 사용한다. 프로덕션 Kotlin 본문을 기준 커밋과 대조했고 Application 선언 분리 외에는 패키지와 import만 바뀌었다.

환경 스크립트 실행과 Wrapper SHA-256 확인 후 다음 명령으로 검증했다.

```powershell
./gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :reader-core:test :app:lintDebug :app:assembleRelease :app:lintRelease ktlintCheck --offline --dependency-verification strict --console=plain
./scripts/check-build-identities.ps1
```

전체 빌드와 서식 검사가 통과했다. JUnit XML 기준 앱73개·코어27개에서 실패/오류/건너뜀은 각 0이며 Lint 두 변형에 오류·경고가 없다. 로컬 debug ID는 `dev.example.ebookviewer.p0`, unsigned release ID는 `dev.example.ebookviewer`로 확인했다. APK 매니페스트에 등록된 Activity·Application·서비스 2개와 코어 계산 클래스가 DEX에 포함됐음을 확인했다.

첫 코어 빌드에서 저장소가 Kotlin 표준 라이브러리의 자동 추가를 끄고 있어 기존 카탈로그 의존성을 명시했다. 코어 테스트에서는 앱 설정 상수에 기대던 테스트 입력을 같은 값의 독립 테스트 자료로 바꿨다. 해결 뒤 코어와 전체 검증이 통과했다. 실기기 설치·계측 실행·정식 서명·원격 CI는 하지 않았다.
