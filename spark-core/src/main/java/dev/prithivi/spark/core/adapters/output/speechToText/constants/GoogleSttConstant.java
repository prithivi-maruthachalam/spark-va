package dev.prithivi.spark.core.adapters.output.speechToText.constants;

import com.google.cloud.speech.v1.RecognitionConfig;
import com.google.cloud.speech.v1.StreamingRecognitionConfig;
import dev.prithivi.spark.core.constants.AudioConstant;

public class GoogleSttConstant {
  public static final String AUDIO_TIMEOUT_ERROR = "OUT_OF_RANGE: Audio Timeout Error";

  public static final String STREAM_TIMEOUT_ERROR =
      "OUT_OF_RANGE: Exceeded maximum allowed stream duration";

  public static final StreamingRecognitionConfig recognitionConfig =
      StreamingRecognitionConfig.newBuilder()
          .setConfig(
              RecognitionConfig.newBuilder()
                  .setEncoding(AudioInputConstant.AUDIO_ENCODING)
                  .setSampleRateHertz(AudioConstant.SAMPLE_RATE)
                  .setLanguageCode(AudioInputConstant.LANGUAGE_CODE)
                  .setAudioChannelCount(AudioInputConstant.CHANNEL_COUNT)
                  .build())
          .setSingleUtterance(false)
          .setInterimResults(false)
          .build();
}
