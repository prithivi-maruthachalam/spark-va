package dev.prithivi.spark.core.adapters.output.textToSpeech.constants;

import com.google.cloud.texttospeech.v1.AudioEncoding;
import com.google.cloud.texttospeech.v1.SsmlVoiceGender;

public class AudioOutputConstant {
  public static final String LANGUAGE_CODE = "en-US";

  public static final SsmlVoiceGender SSML_VOICE_GENDER = SsmlVoiceGender.NEUTRAL;

  public static final AudioEncoding AUDIO_ENCODING = AudioEncoding.LINEAR16;

  public static final double SPEAKING_RATE = 1.0;

  public static final float PITCH = 0.0f;
}
