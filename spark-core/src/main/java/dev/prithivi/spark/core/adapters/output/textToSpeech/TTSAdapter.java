package dev.prithivi.spark.core.adapters.output.textToSpeech;

import com.google.cloud.texttospeech.v1.SynthesisInput;
import com.google.cloud.texttospeech.v1.SynthesizeSpeechResponse;
import com.google.cloud.texttospeech.v1.TextToSpeechClient;
import dev.prithivi.spark.core.adapters.output.textToSpeech.constants.GoogleTtsConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TTSAdapter {
  private final TextToSpeechClient textToSpeechClient;

  public byte[] generateAudioStream(String text) {
    SynthesisInput synthesisInput = SynthesisInput.newBuilder().setText(text).build();
    SynthesizeSpeechResponse response =
        textToSpeechClient.synthesizeSpeech(
            synthesisInput, GoogleTtsConstant.VOICE_PARAMS, GoogleTtsConstant.AUDIO_CONFIG);
    return response.getAudioContent().toByteArray();
  }
}
