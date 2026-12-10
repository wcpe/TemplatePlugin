// 根构建脚本：只做插件版本声明（apply false）。
// 共享配置在 build-logic 约定插件，版本在 gradle/libs.versions.toml（唯一真源）。

plugins {
    // KSP 自 2.3.0 起与 Kotlin 对齐，故 Kotlin 钉在同线 2.3.x 而非 2.5.x
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.taboolib) apply false
    alias(libs.plugins.taboolib.ioc) apply false
    alias(libs.plugins.spotbugs) apply false
    alias(libs.plugins.errorprone) apply false
    // detekt 2.x 起坐标迁至 dev.detekt（1.x 停更）
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.kover) apply false
}