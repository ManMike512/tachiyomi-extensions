import io.github.keiyoushi.gradle.api.ContentWarning

plugins {
    alias(kei.plugins.extension)
}

keiyoushi {
    name = "Lgbtics"
    pkgName = "en.lgbtics.manmike512" // the original's package is signed with another key
    versionCode = 2
    contentWarning = ContentWarning.NSFW
    theme = "madara"

    source {
        lang = "en"
        baseUrl = "https://lgbtics.com"
    }
}
