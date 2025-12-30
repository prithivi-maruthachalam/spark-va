import asyncio
import websockets
import pyaudio
import argparse
import struct
import json

# Audio configuration
FORMAT = pyaudio.paInt16
CHANNELS = 1
RATE = 16000
CHUNK = 4096

BYTES_HEADER_FORMAT = ">I B B Q I"
BYTES_HEADER_SIZE = struct.calcsize(BYTES_HEADER_FORMAT)
RESPONSE_MAGIC_NUMBER = 0x41554430
PROTOCOL_VERSION = 1

async def check_for_response(ws) -> bool:
    try:
        response = await asyncio.wait_for(ws.recv(), timeout=0.01)
        if isinstance(response, str):
            return json.loads(response)
        elif isinstance(response, (bytes, bytearray)):
            return parse_bytes_response(response)
    except asyncio.TimeoutError:
        pass
    return None

def parse_bytes_response(response):
    if len(response) < BYTES_HEADER_SIZE:
        raise ValueError("Received bytes too small")

    magic, version, flags, timestamp_ms, audio_length = struct.unpack_from(BYTES_HEADER_FORMAT, response)
    if magic != RESPONSE_MAGIC_NUMBER:
        raise ValueError("Invalid magic number")
    
    if version != PROTOCOL_VERSION:
        raise ValueError("Invalid protocol version")

    isLastChunk = flags & 1;
    responseType = flags >> 1;

    if responseType != 0:
        raise ValueError(f"Unsuccessful response type: {responseType}")

    print("FLAGS", flags)
    print("IS_LAST_CHUNK", isLastChunk)
    print("RESPONSE_TYPE", responseType)
    print("AUDIO_LENGTH", audio_length)

    return {
        "isLastChunk": bool(isLastChunk == 1),
        "bytes": response[BYTES_HEADER_SIZE: BYTES_HEADER_SIZE + audio_length]
    }
    


async def send_audio(uri):
    """
    Captures audio from the microphone and sends it to the specified WebSocket URI.
    """
    p = pyaudio.PyAudio()
    audio_input_stream = None
    audio_output_stream = None
    
    try:
        # Open audio stream
        audio_input_stream = p.open(format=FORMAT,
                        channels=CHANNELS,
                        rate=RATE,
                        input=True,
                        frames_per_buffer=CHUNK)

        audio_output_stream = p.open(
            format=FORMAT,
            channels=CHANNELS,
            rate=RATE,
            output=True,
            frames_per_buffer=CHUNK
        )
        
        print(f"Connecting to {uri}...")
        async with websockets.connect(uri) as websocket:
            print("Connected. Recording and streaming... (Press Ctrl+C to stop)")
            
            loop = asyncio.get_running_loop()
            
            while True:
                # Read audio data in a non-blocking way
                # PyAudio's read is blocking, so run it in an executor
                # exception_on_overflow=False prevents crashes if the buffer fills up specific to real-time processing
                data = await loop.run_in_executor(None, lambda: audio_input_stream.read(CHUNK, exception_on_overflow=False))
                await websocket.send(data)
                
                response_chunk = await check_for_response(websocket)
                if response_chunk:
                    if "message" in response_chunk:
                        print("Text Response: ", response_chunk["message"])
                    if "bytes" in response_chunk:
                        print(f"Audio Response: {len(response_chunk['bytes']) / 1024} KB")
                        audio_output_stream.write(response_chunk['bytes'])

                    if response_chunk["isLastChunk"] is True:
                        print("\nProcessed last chunk. Stopping...")
                        break
                        
    except KeyboardInterrupt:
        print("\nStopping...")
    except Exception as e:
        print(f"Error: {e}")
    finally:
        if audio_input_stream:
            audio_input_stream.stop_stream()
            audio_input_stream.close()
        if audio_output_stream:
            audio_output_stream.stop_stream()
            audio_output_stream.close()
        p.terminate()

def main():
    parser = argparse.ArgumentParser(description='Stream microphone audio to a WebSocket server.')
    parser.add_argument('--url', type=str, default='ws://localhost:8765', help='WebSocket server URL (default: ws://localhost:8765)')
    args = parser.parse_args()

    try:
        asyncio.run(send_audio(args.url))
    except KeyboardInterrupt:
        pass

if __name__ == "__main__":
    main()
