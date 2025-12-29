#!/bin/bash
wscat -c ws://localhost:8080/va/ws/text -x '{"text": "Tell me a joke about LLMs in more than 20 words. Keep it witty."}' | jq .