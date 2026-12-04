# Antigravity의 Gradle 소스 검증

2026-12-04, Asia/Seoul. 기능별 소스 정리와 구조도는 먼저 `eb90f37`로 커밋하여 [PR #39](https://github.com/AtraFelis/ebook_viewer/pull/39)를 열었다.

Antigravity의 Kotlin 확장이 `:reader-core:compileClasspath`에서 라이브러리 소스를 해석할 때 `annotations-13.0-sources.jar`와 `kotlin-stdlib-2.1.20-sources.jar`에 대한 검증 항목이 없었다. Gradle 보고서가 가리킨 실패 원인은 기존 해시 불일치가 아닌 체크섬 누락이다. 공식 Maven Central JAR와 공개 SHA-1을 대조한 뒤 계산한 SHA-256이 로컬 캐시의 각 파일과도 같은지 확인했다. 메타데이터에 해당 두 파일의 SHA-256만 추가했다.

`local-artifacts/antigravity-import-verification/ide-sources.init.gradle`은 검증을 위해 `compileClasspath`에서 소스 변형을 다시 선택한다. 다음 첫 명령은 수정 전 두 실패를 재현했다. 수정 후에는 두 파일을 정상 해석하고 debug 빌드와 단위 검사 전체가 통과했다.

```powershell
. ./scripts/android-env.ps1
./gradlew.bat -I local-artifacts/antigravity-import-verification/ide-sources.init.gradle :reader-core:checkIdeSourceArtifacts --offline --dependency-verification strict --console=plain
./gradlew.bat -I local-artifacts/antigravity-import-verification/ide-sources.init.gradle :reader-core:checkIdeSourceArtifacts :app:assembleDebug :app:testDebugUnitTest :reader-core:test --offline --dependency-verification strict --console=plain
```

JUnit 합계100개(앱73·코어27), 실패·오류·건너뜀 각 0개이며 코어 결과는 유효한 기존 검사를 재사용했다. 일반 Gradle 실행에서는 IDE가 주입하는 `prepareKotlinIdeaImport` 태스크를 사용할 수 없어, 실제 실패한 소스 해석을 별도 태스크로 검증했다. Antigravity 화면에서 프로젝트를 다시 가져오지는 않았으므로 로그 상단의 `onVariants` 메시지가 다시 나타나는지는 미확인이다. 앱 실기기·정식판 설치는 하지 않았다.
