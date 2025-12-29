package dev.prithivi.spark.core.adapters.output.speechToText.constants;

import com.google.cloud.speech.v1.RecognitionConfig;
import com.google.cloud.speech.v1.RecognitionConfig.AudioEncoding;
import com.google.cloud.speech.v1.StreamingRecognitionConfig;

public class GoogleSttConstant {
  public static final String AUDIO_TIMEOUT_ERROR = "OUT_OF_RANGE: Audio Timeout Error";

  public static final String STREAM_TIMEOUT_ERROR =
      "OUT_OF_RANGE: Exceeded maximum allowed stream duration";

  public static final StreamingRecognitionConfig recognitionConfig =
      StreamingRecognitionConfig.newBuilder()
          .setConfig(
              RecognitionConfig.newBuilder()
                  .setEncoding(AudioEncoding.LINEAR16)
                  .setSampleRateHertz(AudioPropertyConstant.SAMPLE_RATE)
                  .setLanguageCode(AudioPropertyConstant.LANGUAGE_CODE)
                  .setAudioChannelCount(AudioPropertyConstant.CHANNEL_COUNT)
                  .build())
          .setSingleUtterance(false)
          .setInterimResults(false)
          .build();
}
