package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ReleaseInfo(
    val versionName: String,
    val tagName: String,
    val title: String,
    val notes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val latestVersion: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object AppUpdateChecker {
    private val repoRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun isValidRepoFormat(repo: String): Boolean = repoRegex.matches(repo.trim())

    suspend fun checkLatestRelease(
        githubRepo: String,
        currentVersion: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanRepo = githubRepo.trim().removePrefix("https://github.com/").removeSuffix("/").removeSuffix(".git")
        if (!isValidRepoFormat(cleanRepo)) {
            return@withContext UpdateCheckResult.Error("저장소 형식을 'owner/repo'로 입력해 주세요.")
        }

        val url = "https://api.github.com/repos/$cleanRepo/releases/latest"
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Cresc-Android-Updater")
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                when (response.code) {
                    404 -> return@withContext UpdateCheckResult.Error("아직 게시된 Release가 없거나 저장소를 찾을 수 없습니다.")
                    403 -> return@withContext UpdateCheckResult.Error("GitHub API 요청 한도를 초과했습니다. 잠시 후 다시 시도해 주세요.")
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.Error("업데이트 확인 실패 (HTTP ${response.code})")
                }

                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "").trim()
                val latestVersion = normalizeVersion(tagName)
                val releasePageUrl = json.optString("html_url", "https://github.com/$cleanRepo/releases/latest")
                val title = json.optString("name", tagName).ifBlank { tagName }
                val notes = json.optString("body", "").trim()

                var apkUrl: String? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "").ifBlank { null }
                            break
                        }
                    }
                }

                val normalizedCurrent = normalizeVersion(currentVersion)
                if (compareVersions(latestVersion, normalizedCurrent) > 0) {
                    UpdateCheckResult.UpdateAvailable(
                        ReleaseInfo(
                            versionName = latestVersion,
                            tagName = tagName,
                            title = title,
                            notes = notes,
                            releasePageUrl = releasePageUrl,
                            apkDownloadUrl = apkUrl
                        )
                    )
                } else {
                    UpdateCheckResult.UpToDate(
                        currentVersion = normalizedCurrent,
                        latestVersion = latestVersion
                    )
                }
            }
        }.getOrElse { ex ->
            UpdateCheckResult.Error("네트워크 오류: ${ex.localizedMessage ?: "연결할 수 없습니다."}")
        }
    }

    /**
     * Opens the APK download URL (or GitHub Releases page) in the system browser via ACTION_VIEW,
     * avoiding the high-risk REQUEST_INSTALL_PACKAGES permission.
     */
    fun openDownloadInBrowser(context: Context, release: ReleaseInfo): Boolean {
        val target = release.apkDownloadUrl ?: release.releasePageUrl
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V").ifBlank { "0.0.0" }

    fun compareVersions(a: String, b: String): Int {
        val partsA = a.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val partsB = b.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
