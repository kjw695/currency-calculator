# 워니계산기 (Woney Calculator) 개발 · 배포 가이드북

> 마지막 정리일: 2026-12-10  
> 현재 앱 버전: `v1.2.0` (`versionCode 6`) · 패키지명: `com.yourcompany.currencycalculator` · `minSdk 24` / `targetSdk 36`

---

## 1. 로컬 폴더 구조 (`iCloud` 충돌 방지)
- **프로젝트 루트**: `/Users/kim/Desktop/woney.nosync/currency-calculator`
- **Android 프로젝트**: `/Users/kim/Desktop/woney.nosync/currency-calculator/android`
- **개발자 홈페이지 저장소**: `/Users/kim/Desktop/woney.nosync/kjw695.github.io`
- **서명 키스토어 (Git 밖 보관)**:
  - `android/app/build.gradle`의 `WONEY_STORE_FILE`, `WONEY_STORE_PASSWORD`, `WONEY_KEY_ALIAS`, `WONEY_KEY_PASSWORD` 프로퍼티로 자동 서명
  - 현재 Play App Signing 업로드 키 SHA1: `C3:7F:21:8E:B7:6A:ED:AC:2A:13:88:01:A5:EE:31:5E:6F:E3:0D:67` *(재발급 키)*
  - *(구 백업 키: `/Users/kim/Desktop/woney.nosync/keystore/my-release-key.keystore`, SHA1 `FA:7D:2D:...`)*

> ⚠️ **주의**: `Desktop`은 iCloud Drive 동기화 영역이라 간혹 `config 2.xml` 같은 번호 사본이 생길 수 있습니다. 추후 가장 안전한 위치로 옮기려면 `/Users/kim/woney`처럼 홈 폴더 바로 아래로 이동하는 것을 권장합니다.

---

## 2. 일상 수정 · 실기기 테스트 순서 (VS Code + Android Studio)
1. **VS Code**에서 `/Users/kim/Desktop/woney.nosync/currency-calculator` 폴더를 열고 [www/index.html](www/index.html) 수정 및 저장
2. **VS Code 터미널**에서 웹 파일 동기화:
   ```bash
   npm run build
   ```
   *(내부적으로 `npx cap sync android` 실행)*
3. **Android Studio**에서 `/Users/kim/Desktop/woney.nosync/currency-calculator/android` 폴더를 연 상태에서 상단 **▶ (Run `app`)** 버튼 클릭 → 연결된 폰(`SM-G991N`)에 디버그 빌드 실행

### 자주 겪는 빌드 오류 해결법
- **오류 1**: `' ' is not a valid file-based resource name character (.../config 2.xml)` 또는 `* 2.*` 중복 파일 오류
  ```bash
  find /Users/kim/Desktop/woney.nosync/currency-calculator -name "* [0-9].*" -delete
  ```
- **오류 2**: 터미널에서 `Unable to locate a Java Runtime`
  - Android Studio ▶ 버튼을 쓰면 내장 Java로 자동 실행됩니다.
  - 터미널에서 직접 `./gradlew`를 실행할 때는 아래와 같이 `JAVA_HOME` 지정:
    ```bash
    cd /Users/kim/Desktop/woney.nosync/currency-calculator/android
    JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ./gradlew assembleDebug
    ```

---

## 3. Google Play 출시용 서명 빌드(`.aab`) 만들기
1. [android/app/build.gradle](android/app/build.gradle)에서 `versionCode`(매 업로드 시 +1) 및 `versionName` 업데이트
2. 웹 에셋 동기화 후 터미널에서 서명된 `.aab` 바로 빌드:
   ```bash
   cd /Users/kim/Desktop/woney.nosync/currency-calculator
   npm run build
   JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ./android/gradlew -p android bundleRelease
   ```
   - `release` 빌드 시 [android/app/build.gradle](android/app/build.gradle)에서 자동으로 **실제 AdMob 앱 ID**(`ca-app-pub-9892155087017006~7177604907`)와 **실제 배너 ID**가 적용되고, 재발급된 업로드 키로 서명됩니다. (`debug` 빌드는 자동으로 `.debug` 패키지 접미사와 Google 테스트 광고 ID 사용)
3. Finder로 결과 폴더 열기:
   ```bash
   open android/app/build/outputs/bundle/release
   ```
4. 생성된 `app-release.aab` 파일을 **Google Play Console → `테스트 및 출시 → 프로덕션 → 새 버전 만들기`**에 업로드
   - ⚠️ **주의**: `AD_ID` 권한 오류가 뜰 경우, [AndroidManifest.xml](android/app/src/main/AndroidManifest.xml)의 `com.google.android.gms.permission.AD_ID` 외에 **내부/비공개 테스트 트랙에 옛날 버전이 활성 상태로 남아 있는지** 확인하세요.

---

## 4. 외부 URL · 광고(AdMob) · Play Console 체크리스트
- **개발자 홈페이지**: `https://kjw695.github.io/`
- **`app-ads.txt`**: `https://kjw695.github.io/app-ads.txt`
  - 내용: `google.com, pub-9892155087017006, DIRECT, f08c47fec0942fa0`
- **개인정보처리방침 (Notion)**: `https://denim-recorder-da9.notion.site/2b6dd868fd388073981af42bf80369c0`
- **서비스 이용약관**: `https://kjw695.github.io/terms-woney.html`
- **AdMob 개인정보 및 메시지**:
  - **유럽 규정(GDPR/EEA·영국·스위스)** 및 **미국 주 규정** 메시지 게시 필요 (앱 내 UMP SDK 및 `광고 개인정보 설정` 메뉴 연동 완료)
- **Play Console 앱 콘텐츠**:
  - `서비스 약관 URL`, `광고(예)`, `광고 ID(예)`, `데이터 보안(AdMob 4개 유형 수집·공유)` 반영 완료

---

## 5. 주요 반영 이력 (`v1.2.0`, `versionCode 6`)
- **내 환전 (외화 지갑 · 잔액 자동 차감)** 및 **내 환율** 직접 설정/적용 토글 구현 완료
- **5년 환율 추세 차트**, 실시간 수식 미리보기, 퍼센트(%) 버튼 편집, 기록 한도 200건 확장, 키패드 진동(ON/OFF) 반영 완료
- **AdMob · UMP 동의 연동**, `AD_ID` 권한 명시, Android 16(`targetSdk 36`) 및 Edge-to-Edge 대응 완료
