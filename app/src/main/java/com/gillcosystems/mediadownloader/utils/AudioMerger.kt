package com.gillcosystems.mediadownloader.utils

import android.content.Context
import android.os.Environment
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File

class AudioMerger(private val context: Context) {
    fun mergeTracksIntoMix(mixName: String, inputFiles: List<File>, onProgress: (String) -> Unit) {
        if (inputFiles.isEmpty()) return
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Gillco_Mixes/$mixName")
        dir.mkdirs()
        val list = File(dir, "concat_list.txt")
        list.printWriter().use { out -> inputFiles.forEach { out.println("file '${it.absolutePath}'") } }
        val out = File(dir, "$mixName_Final.mp3")
        FFmpegSession.executeAsync("-f concat -safe 0 -i ${list.absolutePath} -c copy ${out.absolutePath}", { s ->
            if (ReturnCode.isSuccess(s.returnCode)) { onProgress("Saved: ${out.absolutePath}"); inputFiles.forEach { it.delete() }; list.delete() }
            else onProgress("Merge failed: ${s.returnCode}")
        }, { l -> onProgress("Processing: ${l.message}") })
    }
}
