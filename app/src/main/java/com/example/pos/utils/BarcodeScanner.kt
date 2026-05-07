package com.example.pos.utils

import android.annotation.SuppressLint
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BarcodeAnalyzer(
    private val onBarcodeDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
        .build()
    
    private val scanner = BarcodeScanning.getClient(options)
    private var isScanning = true
    private val scope = CoroutineScope(Dispatchers.Main)
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null && isScanning) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val barcode = barcodes.firstOrNull()
                    barcode?.rawValue?.let { value ->
                        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
                        isScanning = false // Lock scanning
                        onBarcodeDetected(value)
                        
                        // Re-enable scanning after 0.4 seconds to prevent excessive "double scans" 
                        // but allow fast sequential scanning
                        scope.launch {
                            delay(400)
                            isScanning = true
                        }
                    }
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
