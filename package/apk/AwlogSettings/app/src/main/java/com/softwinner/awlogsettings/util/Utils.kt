package com.softwinner.awlogsettings.util

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.lang.Exception
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Created by
 * @author zhouyuchen@allwinnertech.com
 * @time 2022/12/19 13:30
 */
object Utils {
    fun loadConfigArray(context: Context, resId: Int): Array<String>{
        return context.resources.getStringArray(resId)
    }

    fun zipFolder(file: File, targetFile: File) {
        ZipOutputStream(FileOutputStream(targetFile)).also {
            zipFiles(file.parent?: "" + File.separator, file.name, it)
            it.finish()
            it.close()
        }
    }

    private fun zipFiles(filePath: String?, fileName: String, zipOutputSteam: ZipOutputStream) {
        if (filePath == "") return
        val file = File(filePath, fileName)
        if (file.isFile) {
            val zipEntry = ZipEntry(fileName)
            try {
                val inputStream = FileInputStream(file)
                zipOutputSteam.putNextEntry(zipEntry)
                var len: Int
                val buffer = ByteArray(4096)
                while (inputStream.read(buffer).also { len = it } != -1) {
                    zipOutputSteam.write(buffer, 0, len)
                }
                zipOutputSteam.closeEntry()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            file.listFiles()?.also {
                if (it.isEmpty()) {
                    val zipEntry = ZipEntry(it.toString() + File.separator)
                    zipOutputSteam.putNextEntry(zipEntry)
                    zipOutputSteam.closeEntry()
                }
                for (i in it) {
                    zipFiles(
                        "$filePath${File.separator}$fileName/",
                        i.name,
                        zipOutputSteam
                    )
                }
            }
        }
    }
}