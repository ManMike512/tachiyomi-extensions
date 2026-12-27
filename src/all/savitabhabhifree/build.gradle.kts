import io.github.keiyoushi.gradle.api.ContentWarning

plugins {
    alias(kei.plugins.extension)
}

keiyoushi {
    name = "Savita Bhabhi Free"
    versionCode = 0
    contentWarning = ContentWarning.NSFW

    source {
        lang = "all"
        baseUrl = "https://www.savitabhabhifree.com"
    }

    deeplink {
        host("savitabhabhifree.com")
        host("www.savitabhabhifree.com")
        path("/comic/..*")
    }
}
