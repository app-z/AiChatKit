import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.ImageFormat
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.compressImage
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/**
 * Читает файл и сжимает его, если размер превышает заданный порог.
 * По умолчанию порог — 500 КБ (512 * 1024 байт).
 */
suspend fun PlatformFile.prepareImageForOllama(
    maxFileSizeBytes: Long = 512 * 1024L,
    quality: Int = 80,
    maxDimension: Int = 1024
): ByteArray = withContext(Dispatchers.IO) {
    // 1. Проверяем размер файла на диске до полного чтения
    val fileSize = size()
    val rawBytes = readBytes()

    // 2. Если картинка уже маленькая (проверяем и размер файла, и длину массива), возвращаем как есть
    val actualSize = if (fileSize > 0) fileSize else rawBytes.size.toLong()
    if (actualSize <= maxFileSizeBytes) {
        return@withContext rawBytes
    }

    // 3. Сжимаем тяжелое изображение и уменьшаем его до maxDimension по длинной стороне
    val compressedBytes = FileKit.compressImage(
        bytes = rawBytes,
        quality = quality, // 0..100
        maxWidth = maxDimension,
        maxHeight = maxDimension,
        imageFormat = ImageFormat.JPEG
    )

    // 4. Защита на случай, если после перекодирования в JPEG файл внезапно стал больше (редко, но бывает для PNG)
    if (compressedBytes.size < rawBytes.size) {
        compressedBytes
    } else {
        rawBytes
    }
}
