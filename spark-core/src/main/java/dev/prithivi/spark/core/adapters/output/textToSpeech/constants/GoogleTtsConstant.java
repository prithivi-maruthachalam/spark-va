package dev.prithivi.spark.core.adapters.output.textToSpeech.constants;

import com.google.cloud.texttospeech.v1.AudioConfig;
import com.google.cloud.texttospeech.v1.VoiceSelectionParams;
import dev.prithivi.spark.core.constants.AudioConstant;

public final class GoogleTtsConstant {
  public static final VoiceSelectionParams VOICE_PARAMS =
      VoiceSelectionParams.newBuilder()
          .setLanguageCode(AudioOutputConstant.LANGUAGE_CODE)
          .setName(AudioOutputConstant.VOICE_NAME)
          .build();

  public static final AudioConfig AUDIO_CONFIG =
      AudioConfig.newBuilder()
          .setSampleRateHertz(AudioConstant.SAMPLE_RATE)
          .setAudioEncoding(AudioOutputConstant.AUDIO_ENCODING)
          .setSpeakingRate(AudioOutputConstant.SPEAKING_RATE)
          .setPitch(AudioOutputConstant.PITCH)
          .build();
}
