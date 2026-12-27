# 개인정보 처리방침 — SmokeCurve

**시행일:** 2026년 12월 27일  
**제공자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**지원 연락처:** maanindersinghsidhu@gmail.com  
**온라인 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. 로컬 우선 코어 아키텍처
SmokeCurve는 기본적으로 오프라인으로 작동합니다. 조리 계획, 프로브 체크포인트, 염지 배치, 스모커 프로필은 Android Room 및 DataStore Preferences를 사용하여 기기에 로컬로 저장됩니다. 핵심 바베큐 타임라인, 써멀 곡선, 우드 페어링, 염지 계산 기능을 사용하는 데 계정이나 인터넷 연결이 필요하지 않습니다.

## 2. 선택적 클라우드 동기화 및 인증 (Pro)
설정에서 Google에 로그인하여 Pro 멀티디바이스 동기화를 활성화하는 경우:
- 인증은 Google Credential Manager 및 테넌트 분리된 Firebase 인증 인스턴스 (`smoke-curve-ainer`)를 사용합니다.
- 동기화된 조리 로그, 염지 배치, 스모커 프로필은 비공개 사용자 ID (`/users/{uid}/...`) 아래의 Cloud Firestore (`smoke-curve`)에 저장되며 다른 사용자가 읽을 수 없습니다.
- 언제든지 로그아웃하거나 공개된 계정/데이터 삭제 페이지 (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`)를 통해 삭제를 요청할 수 있습니다.

## 3. 선택적 AI 바크 및 스톨 분석 (Pro)
**"스톨 및 바크 분석"**을 명시적으로 탭하면, SmokeCurve는 조리 권장 사항을 반환할 목적으로만 입력한 온도/시간 텔레메트리 및 Android 사진 선택기로 수동 선택한 사진을 Firebase AI Logic을 통해 Google Gemini (`gemini-2.5-flash`)로 전송합니다. 사진은 백그라운드에서 스캔되지 않습니다.

## 4. 권한 및 결제
- `POST_NOTIFICATIONS`: 지속적인 라이브 조리 단계 알림을 활성화한 경우에만 요청됩니다.
- `INTERNET`: 선택적 Google Play Billing, 선택적 클라우드 동기화, 선택적 AI 바크 분석에만 사용됩니다.
- 결제는 Google Play Billing을 통해 안전하게 처리되며, Northfield Software LTD는 신용카드 번호를 수신하거나 저장하지 않습니다.

## 5. 연락처
질문 또는 데이터 삭제 요청: **maanindersinghsidhu@gmail.com**