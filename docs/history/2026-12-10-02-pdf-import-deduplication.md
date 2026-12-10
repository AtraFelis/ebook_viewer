# PDF 추가 중복 등록 수정

- 화면 개선을 `fd8aa92`로 먼저 커밋했다. 수정 전 API 36 에뮬레이터의 합성 PDF는 원본과 두 앱 복사본의 SHA-256이 같았지만 카탈로그에는 서로 다른 URI로 등록돼 있었다.
- PDF 추가 시 크기가 같은 앱 복사본 후보를 찾고, 조회한 PDF와 후보의 SHA-256을 등록 작업 안에서 비교한다. 일치하면 기존 항목을 반환해 새 복사본이나 기록을 만들지 않는다. 같은 배치의 앞선 항목도 비교에 포함한다. 저장 형식은 변경하지 않는다.
- `gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :reader-core:test :app:lintDebug ktlintCheck --offline --dependency-verification strict` 최종 통과. 앱·코어 단위 100개 통과, Lint 오류·경고 0개. 첫 검사에서 발견한 계측 테스트의 코드 형식을 수정했다.
- API 36 `emulator-5554`, 1080×2400, 420dpi, 글꼴 100%. 다운로드에서 합성 PDF를 처음 선택했을 때 ‘PDF 1개를 추가했어요.’, 같은 파일을 다시 골랐을 때 ‘이미 등록된 PDF가 1개 있어요.’를 확인했다. 두 번째 선택 뒤 카탈로그와 전체 문서 목록 모두 해당 PDF 한 건을 확인했다.
- `adb shell am instrument -w -e methodClass <클래스별 식별자> -e method <메서드> dev.example.ebookviewer.p0.test/dev.example.ebookviewer.P0Instrumentation`으로 아래 4개를 실행해 모두 통과했다.
  - `libraryFeatures` / `samePdfBytesAtDifferentUrisReuseTheRegisteredDocumentAndItsCopy`, `clipDataBatchDeduplicatesAndCatalogReloadKeepsOrganization`
  - `managedStorage` / `batchCopyDeduplicatesAndKeepsTheOriginalFiles`
  - `compact` / `importFailureDuringReadingKeepsStatusAndShowsResultOnHome`
- 서로 다른 URI의 동일 바이트, 같은 크기의 다른 바이트, 한 배치 내 중복, 카탈로그 재개방 뒤 재선택과 책장 관계를 계측에서 확인했다. 이미 중복 등록된 항목의 병합과 실물 기기 검증은 이번 범위에 포함하지 않았다.
