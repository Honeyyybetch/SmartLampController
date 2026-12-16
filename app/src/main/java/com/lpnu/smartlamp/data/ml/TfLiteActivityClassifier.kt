package com.lpnu.smartlamp.data.ml

import android.content.Context
import com.lpnu.smartlamp.domain.repository.ActivityClassifier
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * Л.Р. №6. Модель TensorFlow Lite з assets/activity_model.tflite.
 * Вхід float32 [1, 77], вихід float32 [1, 4]. Перетворення сирих даних — у domain (ActivityFeatures).
 */
class TfLiteActivityClassifier(context: Context) : ActivityClassifier {

    private val interpreter = Interpreter(loadModelFile(context), Interpreter.Options().setNumThreads(2))

    override val inputShape: List<Int> = interpreter.getInputTensor(0).shape().toList()
    override val outputShape: List<Int> = interpreter.getOutputTensor(0).shape().toList()

    override fun predict(features: FloatArray): FloatArray {
        val input = arrayOf(features)
        val output = arrayOf(FloatArray(outputShape.last()))
        interpreter.run(input, output)
        return output[0]
    }

    override fun close() = interpreter.close()

    private fun loadModelFile(context: Context): MappedByteBuffer {
        val fd = context.assets.openFd(MODEL_FILE)
        FileInputStream(fd.fileDescriptor).use { stream ->
            return stream.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
        }
    }

    companion object {
        const val MODEL_FILE = "activity_model.tflite"
    }
}
