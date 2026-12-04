# Ebook Viewer 앱 구조도

2026-12-04, Asia/Seoul. 사용자가 요청한 Diagram Design으로 [앱 구조도](../architecture/ebook-viewer-architecture.html)를 만들고 [개발 문서](../development.md)에 연결했다. 1280×720 가로형 레이아웃과 사용자가 선택한 앱의 라이트 팔레트를 적용했다. 앱 기본 색상은 Android 색상 리소스에서 가져왔으며, HTML은 시스템 글꼴과 인라인 SVG로 표시한다.

현재 체크아웃의 Gradle 설정과 Kotlin 소스에서 `:app`과 `:reader-core`, SAF 이후의 PDF 사본, `PdfWorker`에서 `PdfCanvasView`로 전달하는 비트맵 타일, `AtomicFile`의 이어 읽기 기록, 매니페스트의 격리 서비스를 확인했다.

Diagram Design의 `self_check.py`와 `verify_geometry.py`를 통과했다. Chrome에서 노드 안 글자 여유를 확인해 저장소 라벨 한 줄을 정리하고 다시 렌더링했다. 데스크톱 화면을 직접 확인했고 390px 뷰포트에서 페이지 너비를 넘치지 않으면서 그림 끝까지 가로 스크롤됨을 검증했다. 앱 빌드·단위·기기 테스트는 이 문서 변경에서 실행하지 않았다.
