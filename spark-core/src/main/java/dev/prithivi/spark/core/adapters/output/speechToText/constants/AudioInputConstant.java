package dev.prithivi.spark.core.adapters.output.speechToText.constants;

import com.google.cloud.speech.v1.RecognitionConfig.AudioEncoding;

public final class AudioInputConstant {
  public static final AudioEncoding AUDIO_ENCODING = AudioEncoding.LINEAR16;
  public static final int CHANNEL_COUNT = 1;
  public static final String LANGUAGE_CODE = "en-US";
}
