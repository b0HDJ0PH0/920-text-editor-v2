#!/bin/bash
set -e
export JAVA_HOME=/data/data/com.termux/files/usr/lib/jvm/java-17-openjdk
export PATH=$JAVA_HOME/bin:$PATH

rm -rf fast_build && mkdir -p fast_build/res_compiled fast_build/gen fast_build/obj fast_build/dex

# 1. Генерируем BuildConfig.java для модулей
mkdir -p fast_build/gen/com/jecelyin/editor/v2 fast_build/gen/com/jecelyin/common
cat << 'BC' > fast_build/gen/com/jecelyin/editor/v2/BuildConfig.java
package com.jecelyin.editor.v2;
public final class BuildConfig {
    public static final boolean DEBUG = true;
    public static final String APPLICATION_ID = "com.jecelyin.editor.v2";
    public static final String GOOGLE_BILLING_KEY = "DUMMY";
}
BC
cat << 'BC' > fast_build/gen/com/jecelyin/common/BuildConfig.java
package com.jecelyin.common;
public final class BuildConfig {
    public static final boolean DEBUG = true;
    public static final String GITHUB_USER = "";
    public static final String GITHUB_PWD = "";
}
BC

# 2. Компилируем ресурсы всех модулей и AAR-библиотек через aapt2
echo "=== 1/4: Компиляция ресурсов (aapt2) ==="
IDX=0
for RDIR in styles/src/main/res common/src/main/res file_explorer/src/main/res app/src/main/res standalone_libs/res/*; do
    if [ -d "$RDIR" ]; then
        IDX=$((IDX+1))
        aapt2 compile --dir "$RDIR" -o "fast_build/res_compiled/res_${IDX}.zip"
    fi
done

echo "=== 2/4: Линковка ресурсов и R.java ==="
aapt2 link -o fast_build/unsigned.apk \
    --manifest app/src/main/AndroidManifest.xml \
    -I $HOME/android.jar \
    --auto-add-overlay -A app/src/main/assets -A common/src/main/assets --min-sdk-version 21 --target-sdk-version 28 \
    --extra-packages com.jecelyin.common:com.jecelyin.styles:com.jecelyin.android.file_explorer:android.support.v7.appcompat:android.support.design:android.support.v7.recyclerview:com.afollestad.materialdialogs:com.afollestad.materialdialogs.commons:org.apmem.tools.layouts:com.rengwuxian.materialedittext:me.zhanghai.android.materialprogressbar:com.makeramen.roundedimageview \
    --java fast_build/gen \
    $(printf -- "-R %s " fast_build/res_compiled/*.zip) 2>&1 | grep -v "No package ID 7f" || true

# 3. Компиляция Java-кода 2>&1 | grep -v "No package ID 7f" || true
echo "=== 3/4: Компиляция Java (javac) ==="
CP=$(echo standalone_libs/jars/*.jar | tr ' ' ':')
find app/src/main/java common/src/main/java file_explorer/src/main/java styles/src/main/java fast_build/gen -name "*.java" > fast_build/sources.txt
javac --release 8 -encoding UTF-8 -classpath "$HOME/android.jar:$CP" -d fast_build/obj @fast_build/sources.txt

# 4. Упаковка в DEX и подпись APK
echo "=== 4/4: Сборка DEX и подпись APK ==="
d8 --min-api 16 --lib $HOME/android.jar --output fast_build/dex $(find fast_build/obj -name "*.class") standalone_libs/jars/*.jar
cp fast_build/unsigned.apk fast_build/raw.apk
cd fast_build/dex && zip -u ../raw.apk classes*.dex && cd ../..
mv fast_build/raw.apk fast_build/aligned.apk
apksigner sign --ks ~/ComicAppNJ/build/debug.keystore --ks-pass pass:android --out /storage/emulated/0/Download/920Editor_Custom.apk fast_build/aligned.apk
echo "ГОТОВО! APK сохранен в Download/920Editor_Custom.apk"
