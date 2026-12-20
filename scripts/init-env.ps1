# ============================================================
# Windows에서 .env 자동 생성 준비
# ============================================================

# 강사용 프로젝트에서 두 DB 비밀번호를 자동으로 만들 때 사용하는 PowerShell 스크립트
# 프로젝트 폴더에서 .\scripts\init-env.ps1 실행
# Ex02에서 .env를 직접 작성한 경우 이 과정은 생략함
#
# 명령 처리 중 오류가 발생하면 이후 작업을 중단하도록 설정
$ErrorActionPreference = "Stop"

# $PSScriptRoot는 이 스크립트가 들어 있는 scripts 폴더의 경로
# -Parent로 한 단계 위의 chapter03-lecture 폴더 경로를 구함
$root = Split-Path $PSScriptRoot -Parent

# 프로젝트 경로와 파일 이름을 합쳐 .env를 저장할 위치 설정
$target = Join-Path $root ".env"

# 이미 .env가 있으면 기존 파일을 유지하고 정상 종료함
# 빈 .env 파일도 그대로 두므로 이 경우 비밀번호를 직접 입력해야 함
if (Test-Path $target) { Write-Host "Keeping existing .env"; exit 0 }


# ============================================================
# 비밀번호 생성 함수
# ============================================================

# 호출할 때마다 임의의 16진수 48자리를 반환함
# 앱 계정과 root 계정에 각각 한 번씩 호출함
function New-BoardPassword {

    # 난수를 담을 24바이트 배열 생성
    $data = New-Object byte[] 24

    # 비밀번호를 생성할 때 사용할 난수 생성기 준비
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()

    # GetBytes로 배열에 난수를 채움
    # 오류 발생 여부와 관계없이 finally에서 사용한 자원을 정리함
    try { $rng.GetBytes($data) } finally { $rng.Dispose() }

    # 바이트 하나를 16진수 두 자리로 변환하고 구분 기호를 제거함
    # 예를 들어 0A-2F는 0A2F가 됨. 24바이트를 변환하면 총 48자리임
    return [BitConverter]::ToString($data).Replace("-", "")
}


# ============================================================
# .env.example에서 설정값 읽기
# ============================================================

# 예시 파일을 UTF-8로 읽고 한 줄씩 처리함
# $_는 현재 읽은 줄, $lines는 처리 결과를 모아 둘 변수
$lines = Get-Content (Join-Path $root ".env.example") -Encoding UTF8 | ForEach-Object {

    # DB_PASSWORD= 뒤에 값이 없으면 앱 계정의 비밀번호를 생성함
    if ($_ -eq 'DB_PASSWORD=') { "DB_PASSWORD=$(New-BoardPassword)" }

    # DB_ROOT_PASSWORD= 뒤에 값이 없으면 관리자용 비밀번호를 따로 생성함
    elseif ($_ -eq 'DB_ROOT_PASSWORD=') { "DB_ROOT_PASSWORD=$(New-BoardPassword)" }

    # #으로 시작하는 주석은 제외하고 나머지 줄은 그대로 사용함
    # 예를 들어 DB_USER=boardapp과 WEB_PORT=8088은 원래 값을 유지함
    elseif ($_ -notmatch '^#') { $_ }
}


# ============================================================
# .env 저장과 설정 확인
# ============================================================

# 영문과 숫자 등으로 구성된 설정값을 ASCII로 저장함
# 원본 .env.example은 변경하지 않음
$lines | Set-Content -Path $target -Encoding ASCII

# 화면에는 완료 문구만 출력함
# 비밀번호를 표시하지 않고 Compose 설정을 확인할 때는 docker compose config --quiet 사용
Write-Host "Created .env. Keep it private."
