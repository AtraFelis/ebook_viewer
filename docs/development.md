# 개발 환경과 작업 시작

갱신: 2026-12-04. Windows 로컬 체크아웃은 `C:\Users\cotjs\workspace\ebook_viewer`다. 현재 도구/기능 계약은 [AGENTS](../AGENTS.md), 최신 구현과 검증은 [SESSION](../SESSION.md)을 따른다.

승인 도구는 Kotlin 2.1.20 / AGP 8.7.2 / Gradle Wrapper 8.9 / Temurin JDK 17.0.20.1+1 / compile·target 35 / min 23 / Build Tools 34.0.0이다. 플랫폼 Activity + View/Canvas·PdfRenderer·SAF·AtomicFile을 사용한다. 새 런타임 의존성이나 스택 변경은 별도 승인 대상이다.

## 소스 구조

`:app`은 Android 앱, `:reader-core`는 Android SDK에 의존하지 않는 Kotlin/JVM 모듈이다. `:app`에서 `:reader-core`로만 의존한다.

[앱 구조도](architecture/ebook-viewer-architecture.html)에서 PDF 선택부터 렌더링, 읽기 기록 저장까지 볼 수 있다.

| 위치 | 역할 |
| --- | --- |
| `:app`의 기본 패키지 `dev.example.ebookviewer` | `MainActivity`가 홈·뷰어의 흐름을 연결하고 `ReaderApplication`이 공용 저장소와 표지 로더를 소유한다. |
| `reader`, `reader.render`, `reader.text` | 본문 표시·제스처·읽기 도구, `PdfRenderer`를 사용하는 워커, 현재 페이지 텍스트 서비스. |
| `library`, `library.cover` | 홈·책장 화면과 문서 관리, 표지 로더·서비스. |
| `data`, `settings`, `ui`, `diagnostics` | PDF 사본·읽기 기록과 설정 저장, 설정 화면·표시 정책, 공용 UI, 내부 합성 PDF 생성. |
| `:reader-core`의 `dev.example.ebookviewer.reader.core` | 페이지 배치·자르기·확대 좌표·가시 타일 계산, 페이지 배경색 계산, 렌더 작업 중 개별 페이지의 수명 관리. |

기하·타일 로직은 `:reader-core:test`로 Android 기기 없이 검사한다. 앱의 저장·설정 등은 `:app:testDebugUnitTest`, 화면과 플랫폼 연동은 `:app`의 계측 검사를 사용한다.

## 시작하기

AGENTS → SESSION → CHECKLIST → 해당 계획을 읽고 Git 변경·브랜치·원격을 확인한다. 현재 체크아웃을 사용하며 사용자 디자인/버전 변경을 보존한다. 원격 동기화는 관계를 확인한 뒤 ff-only로 하고 충돌/divergence를 reset/clean/강제 push로 숨기지 않는다.

최초 도구 설치는 [Windows 개발](windows-development.md)을 따른다. 이미 도구가 있으면 다시 설치하지 않고 PowerShell 7에서 아래를 실행한다.

```powershell
Set-Location 'C:\Users\cotjs\workspace\ebook_viewer'
. ./scripts/android-env.ps1
./gradlew.bat :app:assembleDebug :app:testDebugUnitTest :reader-core:test :app:lintDebug ktlintCheck --dependency-verification strict
```

ktlintFormat은 명시적으로 요청한 경우만 실행한다. SDK/JDK·local.properties·서명 키와 개인 산출물은 추적하지 않고 Wrapper JAR·잠금/검증 메타데이터는 보존한다. 비밀번호·PDF 본문·URI·기기 식별자는 Git/공개 로그에 남기지 않는다.

게시 전에는 CI와 같은 변형을 확인한다. debug Lint만으로 release Lint 통과를 가정하지 않는다.

```powershell
./gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :reader-core:test :app:lintDebug :app:assembleRelease :app:lintRelease ktlintCheck --dependency-verification strict --console=plain
./scripts/check-build-identities.ps1
```

앱 내부 PDF 복사본·v7 메타데이터의 저장/삭제/호환 정책은 [ADR0022](adr/0022-managed-pdf-copies.md)를 따른다. 새 등록에는 복사 시간이 추가되며 원본을 옮겨도 내부 복사본은 유지된다. 기존 자료는 다음 열기 때 전환한다.

## 검증과 정리

PC 빌드·문서 작업에는 휴대폰이 필요하지 않다. 필요한 기기 검사 때만 USB 디버깅 승인/잠금 해제를 확인하고 [검증 전략](testing/strategy.md)에 맞춰 관련 검사를 선택한다. 최종 코드의 단위 84개와 기기 일부 검증은 과거 실행 결과이며 환경 복원이나 새 기기 성능을 보장하지 않는다.

문서·아이콘 표시만의 변경에서 전체 기기/장시간 검사를 반복하지 않는다. 종료 때 실제 결과·미실행·미결을 기록한다. [파일 정리 기준](maintenance.md)에 따라 재생성 캐시와 보존할 배포/증거를 구분한다. 정식 업데이트는 [개인용 빌드](personal-release.md)를 따른다.
