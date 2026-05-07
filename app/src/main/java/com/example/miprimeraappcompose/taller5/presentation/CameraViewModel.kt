package com.example.miprimeraappcompose.taller5.presentation

import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor() : ViewModel() {

    private val _detectedIngredients = MutableStateFlow<List<String>>(emptyList())
    val detectedIngredients: StateFlow<List<String>> = _detectedIngredients.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.75f)
            .build()
    )

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    fun analyzeImage(imageProxy: ImageProxy, onAnalysisComplete: (List<String>) -> Unit) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            _isAnalyzing.value = true
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            
            labeler.process(image)
                .addOnSuccessListener { labels ->
                    val ingredients = labels.map { it.text }
                    _detectedIngredients.value = ingredients
                    onAnalysisComplete(ingredients)
                }
                .addOnFailureListener {
                    // Manejar error
                }
                .addOnCompleteListener {
                    _isAnalyzing.value = false
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
