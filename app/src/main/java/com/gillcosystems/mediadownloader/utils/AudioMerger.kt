package com.gillcosystems.mediadownloader.utils

import android.content.Context
import android.os.Environment
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File

class AudioMerger(private val context: Context) {

    fun mergeTracksIntoMix(mixName: String, inputFiles: List<File>, onProgress: (String) -> Unit) {
        if (inputFiles.isEmpty()) return

        // CRITICAL FIX FOR TAB S8 ULTRA (Android 12+):
        // Uses app-specific directory to bypass Scoped Storage permission blocks.
        val appMusicDir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
        val mixFolder = File(appMusicDir, "Gillco_Mixes/$mixName")
        mixFolder.mkdirs()

        val concatListFile = File(mixFolder, "concat_list.txt")
        concatListFile.printWriter().use { out -> inputFiles.forEach { file -> out.println("file '${file.absolutePath}'") } }

        val finalMixFile = File(mixFolder, "$mixName_Final.mp3")
        val command = "-f concat -safe 0 -i ${concatListFile.absolutePath} -c copy ${finalMixFile.absolutePath}"

        onProgress("Starting audio merge...")

        FFmpegSession.executeAsync(command, { session ->
            if (ReturnCode.isSuccess(session.returnCode)) {
                onProgress("Success! Saved to: ${finalMixFile.absolutePath}")
                inputFiles.forEach { it.delete() }
                concatListFile.delete()
            } else {
                onProgress("Merge failed: ${session.returnCode}")
            }
        }, { log -> onProgress("Processing: ${log.message}") })
    }
}
