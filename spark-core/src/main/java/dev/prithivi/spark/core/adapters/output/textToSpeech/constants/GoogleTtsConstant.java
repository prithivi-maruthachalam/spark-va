package dev.prithivi.spark.core.adapters.output.textToSpeech.constants;

import com.google.cloud.texttospeech.v1.AudioConfig;
import com.google.cloud.texttospeech.v1.VoiceSelectionParams;

public class GoogleTtsConstant {
  public static final VoiceSelectionParams VOICE_PARAMS =
      VoiceSelectionParams.newBuilder()
          .setLanguageCode(AudioOutputConstant.LANGUAGE_CODE)
          .setSsmlGender(AudioOutputConstant.SSML_VOICE_GENDER)
          .build();

  public static final AudioConfig AUDIO_CONFIG =
      AudioConfig.newBuilder()
          .setAudioEncoding(AudioOutputConstant.AUDIO_ENCODING)
          .setSpeakingRate(AudioOutputConstant.SPEAKING_RATE)
          .setPitch(AudioOutputConstant.PITCH)
          .build();
}
