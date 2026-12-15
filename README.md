<div align="center">

# SimpMusic WireGuard

**WireGuard 설정 및 사용 안내**

Android용 SimpMusic WireGuard 커스텀 빌드의 WireGuard 기능을 설정하는 방법입니다.

</div>

---

## 목차

- [1. WireGuard 설정 화면 열기](#1-wireguard-설정-화면-열기)
- [2. 설정 파일 가져오기 또는 편집](#2-설정-파일-가져오기-또는-편집)
- [3. WireGuard 활성화 및 앱 재시작](#3-wireguard-활성화-및-앱-재시작)
- [4. 연결 상태 확인](#4-연결-상태-확인)
- [문제 해결 및 주의사항](#문제-해결-및-주의사항)

## 1. WireGuard 설정 화면 열기

앱의 **설정(Settings) → WireGuard** 메뉴로 이동합니다.

## 2. 설정 파일 가져오기 또는 편집

WireGuard 화면에서 아래 두 가지 방법 중 하나로 터널 설정을 등록할 수 있습니다.

### 방법 A: `.conf` 파일 가져오기

**WireGuard .conf 파일 가져오기**를 선택하고 기기에 저장된 WireGuard 설정 파일을 불러옵니다.

> 가져오기는 현재 등록된 설정을 파일의 내용으로 교체합니다. 기존 설정이 필요하다면 먼저 백업해 주세요.

### 방법 B: 등록된 설정 직접 편집

**설정 내용 편집**을 선택하면 등록된 터널 설정을 직접 수정할 수 있습니다.

<div align="center">
  <img src="docs/images/wireguard-settings.png" alt="WireGuard 설정 화면: 연결 스위치, conf 파일 가져오기, 설정 내용 편집" width="720" />
  <p><em>WireGuard 설정 화면</em></p>
</div>

## 3. WireGuard 활성화 및 앱 재시작

설정 등록을 마친 뒤 WireGuard 항목 오른쪽의 스위치를 켭니다.

WireGuard를 활성화하는 과정에서 앱 재시작 확인 창이 표시될 수 있습니다. 안내 창에서 **재시작**을 선택해 앱을 다시 실행합니다.

<div align="center">
  <img src="docs/images/wireguard-restart.png" alt="WireGuard 기능 활성화를 위해 앱 재시작을 요청하는 안내 창" width="720" />
  <p><em>WireGuard 활성화를 위한 앱 재시작 안내</em></p>
</div>

## 4. 연결 상태 확인

앱이 다시 실행된 후 설정의 WireGuard 메뉴로 돌아가 스위치와 상태 문구를 확인합니다.

- **설정 등록됨 · 연결 안 됨**: 설정은 등록되어 있지만 연결된 상태는 아닙니다.
- 스위치를 켰는데 연결되지 않는다면 `.conf` 파일의 내용과 서버 측 설정을 확인하세요.

> 설정이 등록되었다는 표시만으로 VPN 연결이 성공했다고 판단하면 안 됩니다. 현재 화면에 연결 성공을 보여주는 별도 표시가 확인되지 않는 경우, 실제 연결 여부는 네트워크 상태 등으로 추가 확인해야 합니다.

## 문제 해결 및 주의사항

- `.conf` 파일은 본인이 사용할 권한이 있는 유효한 WireGuard 설정이어야 합니다.
- 설정 파일을 가져오면 기존 설정이 교체될 수 있으므로 필요한 설정은 미리 백업하세요.
- 앱 재시작 안내가 표시되면 **재시작**을 선택하세요.
- 연결되지 않으면 설정 파일의 키, 주소, 엔드포인트 및 서버 상태를 확인하세요. 개인 키나 설정 파일 전체를 공개 저장소나 이슈에 올리지 마세요.
- 메뉴 이름이나 화면은 앱 버전에 따라 달라질 수 있습니다.

---

## 프로젝트 안내

이 저장소는 [SimpMusic](https://github.com/maxrave-dev/SimpMusic)을 기반으로 한 WireGuard 관련 커스텀 프로젝트입니다. 원본 프로젝트의 기능, 라이선스 및 공지 사항은 [원본 SimpMusic 저장소](https://github.com/maxrave-dev/SimpMusic)를 참고하세요.

- 소스 코드: [Darfin-Dev/SimpMusic-Wireguard](https://github.com/Darfin-Dev/SimpMusic-Wireguard)
- 원본 프로젝트: [maxrave-dev/SimpMusic](https://github.com/maxrave-dev/SimpMusic)
