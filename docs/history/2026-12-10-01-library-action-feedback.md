# PDF 추가와 책장 조작 안내

- 기준 커밋 `93a5b13`, 작업 브랜치 `codex/library-action-feedback`. 화면별 변경은 [디자인 문서](../design.md#android-앱-반영-및-확인)에 기록했다.
- JDK와 Android SDK는 기존 프로젝트에 설치된 도구를 사용했다. `gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug ktlintCheck --offline --dependency-verification strict` 최종 통과. 앱 단위 테스트 73개, Lint 오류·경고 0개. 처음 실행에서 발견한 ktlint 형식 오류는 수정했다.
- API 36 `emulator-5554`, 1080×2400, 420dpi, 글꼴 100%, 어두운 테마. 기존 설치의 버전 코드가 더 높아 디버그 APK를 `adb install -r -d`로 교체했다. 합성 PDF를 파일 선택기로 추가하고 버튼 바로 아래 결과를 확인했다. 책장 선택 화면의 제목·개수 버튼, ‘남겨두기’ 켜짐/꺼짐별 안내와 ‘책장 보기’, 삭제 확인창과 취소 후 문서 유지도 직접 확인했다.
- `adb shell am instrument -w -e methodClass <종류> -e method <메서드> dev.example.ebookviewer.p0.test/dev.example.ebookviewer.P0Instrumentation`으로 아래 세 검사를 각각 실행했고 최종 3개 모두 통과했다.
  - `libraryInteraction` / `moveAndRegisteredDocumentPickerPreserveOtherShelvesAndDrafts`
  - `libraryDeletion` / `warningsUseCenteredDialogsAndCancellationAndDeletionPreserveOriginals`
  - `compact` / `importFailureDuringReadingKeepsStatusAndShowsResultOnHome`. 첫 실행에서 합성 문서의 비동기 페이지 준비가 상태 문구를 바꾼 뒤 단언에 실패했다. 전체 페이지 준비 후 진행하도록 테스트를 수정해 재실행했다.
- 같은 합성 파일을 선택기에서 다시 골랐을 때 재등록되는 기존 현상을 재현했다. 같은 URI로 인식된 기등록 결과의 화면과 혼합 결과는 이번 수동 검증에서 재현하지 못했다. 실물 기기, 전체 계측, 큰 글꼴과 좁은 화면은 미실행.
