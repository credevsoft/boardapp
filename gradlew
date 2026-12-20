#!/bin/sh

#
# Copyright © 2015 the original authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# SPDX-License-Identifier: Apache-2.0
#

# ============================================================
# Linux에서 실행할 Gradle Wrapper의 경로 확인
# ============================================================

# Ex08의 Dockerfile은 Linux 빌드 환경에서 ./gradlew를 실행함
# Windows에서 Docker Desktop을 사용해도 Docker 이미지 안에서는 이 파일을 사용함
#
# 첫 줄의 #!/bin/sh는 이 스크립트를 /bin/sh로 실행하라는 의미
# POSIX 셸의 함수와 변수 치환, 명령 치환 등을 사용하므로 해당 기능을 지원하는 셸이 필요함
# 다른 호환 셸을 지정할 때는 ksh gradlew처럼 셸 이름을 앞에 붙여 실행할 수 있음
#
# Gradle이 이 파일을 만들 때 사용한 unixStartScript.txt 원본
# https://github.com/gradle/gradle/blob/3d91ce3b8caaf77ad09f381f43615b715b53f72c/platforms/jvm/plugins-application/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt
#
# $0은 실행한 스크립트의 경로
# 예를 들어 ./gradlew test bootJar로 실행하면 app_path에 ./gradlew를 저장함
app_path=$0

# app_path에서 파일명을 제외한 폴더 경로를 APP_HOME에 저장함
# -h로 심볼릭 링크인지 검사하고 링크가 이어지면 실제 파일을 찾을 때까지 반복함
while
    APP_HOME=${app_path%"${app_path##*/}"}
    [ -h "$app_path" ]
do

    # ls -ld의 결과에서 링크가 가리키는 경로를 구함
    # 절대 경로이면 그대로 사용하고 상대 경로이면 앞에서 구한 폴더 경로와 합침
    ls=$( ls -ld "$app_path" )
    link=${ls#*' -> '}
    case $link in             #(
      /*)   app_path=$link ;; #(
      *)    app_path=$APP_HOME$link ;;
    esac
done

# 마지막 슬래시 뒤의 파일명만 추출해 Gradle에 전달할 실행 이름으로 사용함
# 예를 들어 ./gradlew에서 gradlew만 남음
# 아래의 shellcheck 주석은 셸 문법 검사 도구에 전달할 지시문
# shellcheck disable=SC2034
APP_BASE_NAME=${0##*/}

# gradle/wrapper/gradle-wrapper.jar를 찾을 기준 폴더의 절대 경로를 구함
# 폴더 경로가 비어 있으면 현재 폴더를 사용함
# CDPATH 설정으로 cd가 출력할 수 있는 경로는 버리고 실제 작업 경로만 저장함
APP_HOME=$( cd -P "${APP_HOME:-./}" > /dev/null && printf '%s\n' "$PWD" ) || exit


# ============================================================
# 경고와 오류 처리 및 운영체제 확인
# ============================================================

# 프로세스가 동시에 열 수 있는 파일 수를 시스템 상한에 맞추기 위한 설정
# 실제 상한 조회와 변경은 아래의 ulimit 명령에서 처리함
MAX_FD=maximum

# 경고 내용을 표준 오류로 출력하고 다음 명령을 계속 실행함
warn () {
    echo "$*"
} >&2

# 오류 내용을 표준 오류로 출력한 뒤 종료 코드 1을 반환하고 실행을 중단함
die () {
    echo
    echo "$*"
    echo
    exit 1
} >&2

# 운영체제를 구분할 변수를 모두 false로 초기화함
# uname으로 확인한 운영체제에 해당하는 변수만 true로 변경함
# 예를 들어 macOS에서는 Darwin이 조회되므로 darwin이 true가 됨
cygwin=false
msys=false
darwin=false
nonstop=false
case "$( uname )" in                #(
  CYGWIN* )         cygwin=true  ;; #(
  Darwin* )         darwin=true  ;; #(
  MSYS* | MINGW* )  msys=true    ;; #(
  NONSTOP* )        nonstop=true ;;
esac


# ============================================================
# Gradle을 실행할 Java 경로 설정
# ============================================================

# JAVA_HOME을 지정했으면 해당 설치 폴더에서 Java 실행 파일을 찾음
# 먼저 일부 IBM AIX용 JDK가 사용하는 jre/sh/java 경로를 검사함
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then

        # 해당 위치에서 Java를 실행할 수 있으면 이 경로를 사용함
        JAVACMD=$JAVA_HOME/jre/sh/java
    else

        # 일반적인 JDK에서는 설치 폴더의 bin 아래에 있는 java를 사용함
        JAVACMD=$JAVA_HOME/bin/java
    fi

    # -x는 지정한 파일을 실행할 수 있는지 확인하는 조건
    # JAVA_HOME이 설정돼 있어도 해당 경로에서 실행할 수 없으면 오류를 출력하고 종료함
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else

    # JAVA_HOME이 비어 있으면 PATH에서 java 명령을 조회함
    # 여기서도 찾지 못하면 설치 경로를 지정하라는 안내를 출력하고 종료함
    JAVACMD=java
    if ! command -v java >/dev/null 2>&1
    then
        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
fi


# ============================================================
# 프로세스가 동시에 열 수 있는 파일 수 설정
# ============================================================

# Cygwin, macOS, NonStop에서는 이 조정을 생략함
# MAX_FD가 maximum처럼 max로 시작하면 시스템에서 허용하는 상한을 조회함
if ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then
    case $MAX_FD in #(
      max*)

        # ulimit -H -n으로 열 수 있는 파일 수의 상한을 조회함
        # 사용 중인 셸에서 옵션을 지원하지 않아 조회에 실패하면 경고를 출력함
        # shellcheck disable=SC2039,SC3045
        MAX_FD=$( ulimit -H -n ) ||
            warn "Could not query maximum file descriptor limit"
    esac

    # MAX_FD가 비어 있거나 soft이면 기존 설정을 유지하고 나머지 경우에는 변경을 시도함
    case $MAX_FD in  #(
      '' | soft) :;; #(
      *)

        # 프로세스가 열 수 있는 파일 수의 한도를 MAX_FD에 맞춰 설정함
        # 한도를 조정할 수 없으면 경고를 출력함
        # shellcheck disable=SC2039,SC3045
        ulimit -n "$MAX_FD" ||
            warn "Could not set maximum file descriptor limit to $MAX_FD"
    esac
fi


# ============================================================
# Cygwin과 MSYS에서 경로 변환
# ============================================================

# Windows에서 유닉스 방식의 셸을 사용할 때 적용함
# cygpath로 프로젝트 경로를 Windows에서도 사용할 수 있는 형식으로 변환함
if "$cygwin" || "$msys" ; then
    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )

    # 셸이 Java를 실행할 수 있도록 실행 파일 경로를 유닉스 형식으로 변환함
    JAVACMD=$( cygpath --unix "$JAVACMD" )

    # 명령에 입력한 인수 중 경로에 해당하는 값만 변환함
    #
    # -로 시작하는 값         | 옵션으로 보고 그대로 사용함
    # /로 시작하는 경로       | 첫 번째 경로가 존재하면 cygpath로 변환함
    # test, bootJar 등의 이름 | 작업 이름을 그대로 사용함
    for arg do
        if
            case $arg in                                #(
              -*)   false ;;                            #(
              /?*)  t=${arg#/} t=/${t%%/*}
                    [ -e "$t" ] ;;                      #(
              *)    false ;;
            esac
        then
            arg=$( cygpath --path --ignore --mixed "$arg" )
        fi

        # shift로 첫 인수를 빼고 처리한 인수를 set으로 맨 뒤에 추가함
        # for는 처음 전달된 인수 목록을 기준으로 반복하므로 한 바퀴를 마치면 원래 순서가 유지됨
        shift
        set -- "$@" "$arg"
    done
fi


# ============================================================
# Java 실행 옵션과 Gradle 작업 전달
# ============================================================

# Wrapper를 시작하는 JVM의 최대 힙 크기와 초기 힙 크기를 각각 64MiB로 설정함
# 추가 옵션은 JAVA_OPTS와 GRADLE_OPTS 환경변수로 전달할 수 있음
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Gradle 실행 이름과 Wrapper JAR 경로를 사용자가 입력한 인수 앞에 추가함
# 예를 들어 ./gradlew test bootJar로 실행하면 "$@"는 test와 bootJar를 각각 전달함
# 경로에 공백이 있어도 인수가 나뉘지 않도록 큰따옴표를 사용함
set -- \
        "-Dorg.gradle.appname=$APP_BASE_NAME" \
        -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
        "$@"

# 다음 단계에서 JVM 옵션을 나눌 xargs 명령을 찾지 못하면 오류를 출력하고 종료함
if ! command -v xargs >/dev/null 2>&1
then
    die "xargs is not available"
fi

# 여러 POSIX 셸에서 사용할 수 있도록 Bash 전용 배열 없이 JVM 옵션을 처리함
#
# printf   | 기본 옵션과 JAVA_OPTS, GRADLE_OPTS의 값을 모음
# xargs    | 따옴표를 고려해 인수를 한 줄에 하나씩 분리함
# sed와 tr | 특수 문자를 처리하고 줄바꿈을 공백으로 변경함
# eval     | set 명령으로 JVM 옵션을 기존 인수 목록 앞에 추가함
#
# 환경변수에는 JVM 옵션을 지정함
# 줄바꿈이나 짝이 맞지 않는 따옴표가 포함되면 옵션 전달에 실패할 수 있음
eval "set -- $(
        printf '%s\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |
        xargs -n1 |
        sed ' s~[^-[:alnum:]+,./:=@_]~\\&~g; ' |
        tr '\n' ' '
    )" '"$@"'

# exec로 현재 셸 프로세스를 Java 프로세스로 교체함
# Ex08의 Dockerfile에서 전달한 test와 bootJar 작업을 Gradle이 실행함
exec "$JAVACMD" "$@"
