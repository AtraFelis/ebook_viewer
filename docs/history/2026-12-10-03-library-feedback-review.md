# PR #40 라이브러리 안내 리뷰 보완

[PR #40](https://github.com/AtraFelis/ebook_viewer/pull/40)의 `997a8f1`에서 Android CI [PR 검사](https://github.com/AtraFelis/ebook_viewer/actions/runs/48565897154)와 [푸시 검사](https://github.com/AtraFelis/ebook_viewer/actions/runs/48565829185)가 모두 통과했다. CodeRabbit의 실제 완료 리뷰에서 인라인 지적 두 건을 확인했다.

- [가져오기 결과 위치](https://github.com/AtraFelis/ebook_viewer/pull/40#discussion_r4873846907). 홈은 PDF 추가 버튼 아래에 결과를 표시한다. 완료 시 이미 문서 목록에 있으면 해당 화면 상단에도 결과를 표시한다. 별도 목록으로 이동할 때 이전 목록의 안내를 지우며, 읽기 중 완료 결과는 홈 복귀까지 보류하는 기존 경로를 유지한다.
- [책장 이동 후 화면 전환](https://github.com/AtraFelis/ebook_viewer/pull/40#discussion_r4873846886). 저장 완료 시 문서 관리나 순서 편집이 열려 있을 때만 편집을 닫는다. 사용자가 먼저 편집을 닫았으면 출발 책장을 유지하고 이동 안내와 대상 책장 이동 버튼을 표시한다.

## 검증

- 기존 Android SDK와 JDK로 `gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :reader-core:test :app:lintDebug :app:assembleRelease :app:lintRelease ktlintCheck --offline --dependency-verification strict --console=plain` 성공. 단위 100개, debug/release Lint 오류·경고 0개. 식별자 검사 스크립트는 이 worktree에 전용 SDK가 없어 시작 단계에서 실패했고, 동일한 aapt2 검사로 두 APK의 ID·버전·debuggable 및 Wrapper SHA-256을 확인했다.
- API 36 에뮬레이터에서 `adb shell am instrument -w -e methodClass <클래스 식별자> -e method <메서드> dev.example.ebookviewer.p0.test/dev.example.ebookviewer.P0Instrumentation`으로 관련 5개를 실행했다. 전체 계측 및 실물 기기는 미실행.
  - `compact`: `importResultAppearsInTheDocumentListWhenItFinishesAfterNavigation`, `importFailureDuringReadingKeepsStatusAndShowsResultOnHome`
  - `libraryInteraction`: `compactListKeepsTitlesAndScopeSpecificSelectionFooter`, `moveAndRegisteredDocumentPickerPreserveOtherShelvesAndDrafts`
  - `libraryFeatures`: `samePdfBytesAtDifferentUrisReuseTheRegisteredDocumentAndItsCopy`

## 게시 및 원격 결과

- `bf2a3ef`를 PR #40의 기존 브랜치에 푸시했다. 해당 head의 [PR CI](https://github.com/AtraFelis/ebook_viewer/actions/runs/48568693579)와 [푸시 CI](https://github.com/AtraFelis/ebook_viewer/actions/runs/48568674120)가 모두 통과했다. 인라인 지적 두 건에 수정·검증 결과를 답하고 해결 상태를 확인했다.
- [첫 코드 리뷰](https://github.com/AtraFelis/ebook_viewer/pull/40#pullrequestreview-6281735031)는 `997a8f1`에 실제 제출됐다. `bf2a3ef`의 [수동 재검토 요청](https://github.com/AtraFelis/ebook_viewer/pull/40#issuecomment-7589334163)은 [포함 리뷰 한도](https://github.com/AtraFelis/ebook_viewer/pull/40#issuecomment-7588922125)로 건너뛰었다. [스레드 후속 응답](https://github.com/AtraFelis/ebook_viewer/pull/40#pullrequestreview-6281838585)과 체크의 SUCCESS는 새 코드 리뷰 완료 근거가 아니다.
- 사용자가 2026-12-11 00:40(KST)에 [PR #40](https://github.com/AtraFelis/ebook_viewer/pull/40)을 `main`에 병합했다. 병합 커밋 `86fd1c1`의 [main CI](https://github.com/AtraFelis/ebook_viewer/actions/runs/48583241528)가 통과했다. 현재 작업 트리에서 로컬 `main`을 같은 커밋으로 fast-forward했다. 이후 정리는 Markdown 문서만 수정해 앱 테스트를 다시 실행하지 않았다.
